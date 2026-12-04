package com.sample.tasks.core.network

import com.sample.tasks.core.domain.session.SessionTokenProvider
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AuthInterceptorTest {

    private val server = MockWebServer()
    private val sessionTokenProvider = FakeSessionTokenProvider()
    private val client = OkHttpClient.Builder().addInterceptor(AuthInterceptor(sessionTokenProvider)).build()

    @Before
    fun setUp() {
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
    }

    @Test
    fun `token is sent as a bearer header`() {
        sessionTokenProvider.token = "abc"
        server.enqueue(MockResponse(code = 200))

        call()

        assertEquals("Bearer abc", server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `no header is sent without a session`() {
        server.enqueue(MockResponse(code = 200))

        call()

        assertNull(server.takeRequest().headers["Authorization"])
    }

    @Test
    fun `401 with a token ends the session`() {
        sessionTokenProvider.token = "abc"
        server.enqueue(MockResponse(code = 401))

        call()

        assertEquals("abc", sessionTokenProvider.rejectedToken)
    }

    @Test
    fun `401 without a token does not end a session`() {
        server.enqueue(MockResponse(code = 401))

        call()

        assertNull(sessionTokenProvider.rejectedToken)
    }

    private fun call() {
        client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()
    }

    private class FakeSessionTokenProvider : SessionTokenProvider {
        override var token: String? = null
        var rejectedToken: String? = null

        override fun onUnauthorized(rejectedToken: String) {
            this.rejectedToken = rejectedToken
        }
    }
}
