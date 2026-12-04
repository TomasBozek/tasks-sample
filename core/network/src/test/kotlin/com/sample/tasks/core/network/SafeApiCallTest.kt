package com.sample.tasks.core.network

import com.sample.tasks.core.domain.error.BadRequestException
import com.sample.tasks.core.domain.error.ConflictException
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.core.domain.error.NotFoundException
import com.sample.tasks.core.domain.error.ServerErrorException
import com.sample.tasks.core.domain.error.UnauthorizedException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.time.Instant

class SafeApiCallTest {

    @Test
    fun `http status codes become domain exceptions`() = runTest {
        assertTrue(failureOf { throw httpException(400) } is BadRequestException)
        assertTrue(failureOf { throw httpException(422) } is BadRequestException)
        assertTrue(failureOf { throw httpException(401) } is UnauthorizedException)
        assertTrue(failureOf { throw httpException(404) } is NotFoundException)
        assertTrue(failureOf { throw httpException(409) } is ConflictException)
        assertTrue(failureOf { throw httpException(408) } is ServerErrorException)
        assertTrue(failureOf { throw httpException(429) } is ServerErrorException)
        assertTrue(failureOf { throw httpException(503) } is ServerErrorException)
        assertTrue(failureOf { throw httpException(403) } is InternalErrorException)
    }

    @Test
    fun `io failure becomes no connection`() = runTest {
        assertTrue(failureOf { throw IOException() } is NoConnectionException)
    }

    @Test
    fun `invalid response body becomes internal error`() = runTest {
        assertTrue(failureOf { throw SerializationException() } is InternalErrorException)
        assertTrue(failureOf { Instant.parse("not a date") } is InternalErrorException)
    }

    private suspend fun failureOf(call: suspend () -> Unit): Throwable? =
        runCatching { safeApiCall(call) }.exceptionOrNull()

    private fun httpException(code: Int): HttpException =
        HttpException(Response.error<Unit>(code, "{}".toResponseBody()))
}
