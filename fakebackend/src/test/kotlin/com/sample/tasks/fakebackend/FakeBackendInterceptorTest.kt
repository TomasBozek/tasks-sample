package com.sample.tasks.fakebackend

import com.sample.tasks.feature.devtools.api.ServerSimulationSettings
import com.sample.tasks.feature.devtools.api.SimulatedFailure
import com.sample.tasks.feature.devtools.api.SimulatedLatency
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FakeBackendInterceptorTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val json = Json
    private val stateFile by lazy { File(temporaryFolder.root, "state.json") }

    @Test
    fun `demo user signs in and the token is accepted`() {
        val client = client()

        val response = client.login(FakeBackendSeed.DEMO_EMAIL, FakeBackendSeed.DEMO_PASSWORD)

        assertEquals(200, response.first)
        assertEquals(200, client.get(path = "/tasks", token = response.second.field("token")).first)
    }

    @Test
    fun `wrong password is rejected`() {
        assertEquals(401, client().login(FakeBackendSeed.DEMO_EMAIL, "wrong").first)
    }

    @Test
    fun `request without a token is rejected`() {
        assertEquals(401, client().get(path = "/tasks", token = null).first)
    }

    @Test
    fun `sessions survive a restart of the server`() {
        val token = client().token()

        assertEquals(200, client().get(path = "/tasks", token = token).first)
    }

    @Test
    fun `a new task is stored with version 1`() {
        val client = client()
        val token = client.token()

        val response = client.put(path = "/tasks/new-task", token = token, body = body(title = "New", version = null))

        assertEquals(200, response.first)
        assertEquals(1, response.second.field("version").toInt())
    }

    @Test
    fun `a write based on a version another session replaced is rejected with the server copy`() {
        val client = client()
        val token = client.token()
        val otherToken = client.token()
        client.put(path = "/tasks/new-task", token = token, body = body(title = "First", version = null))
        client.put(path = "/tasks/new-task", token = otherToken, body = body(title = "Second", version = 1))

        val response = client.put(path = "/tasks/new-task", token = token, body = body(title = "Stale", version = 1))

        assertEquals(409, response.first)
        assertEquals("Second", response.second.field("title"))
    }

    @Test
    fun `a write after the session's own lost response is stored`() {
        val client = client()
        val token = client.token()
        client.put(path = "/tasks/new-task", token = token, body = body(title = "First", version = null))
        client.put(path = "/tasks/new-task", token = token, body = body(title = "Second", version = 1))

        val response = client.put(path = "/tasks/new-task", token = token, body = body(title = "Third", version = 1))

        assertEquals(200, response.first)
        assertEquals(3, response.second.field("version").toInt())
    }

    @Test
    fun `deleting a task another session changed is rejected with the server copy`() {
        val client = client()
        val token = client.token()
        val otherToken = client.token()
        client.put(path = "/tasks/new-task", token = token, body = body(title = "First", version = null))
        client.put(path = "/tasks/new-task", token = otherToken, body = body(title = "Second", version = 1))

        val response = client.delete(path = "/tasks/new-task?version=1", token = token)

        assertEquals(409, response.first)
        assertEquals("Second", response.second.field("title"))
    }

    @Test
    fun `deleting a task that is gone answers 404`() {
        val client = client()
        val token = client.token()
        client.put(path = "/tasks/new-task", token = token, body = body(title = "New", version = null))

        assertEquals(204, client.delete(path = "/tasks/new-task?version=1", token = token).first)
        assertEquals(404, client.delete(path = "/tasks/new-task?version=1", token = token).first)
    }

    @Test
    fun `a title over the limit is rejected`() {
        val client = client()

        val response = client.put(
            path = "/tasks/new-task",
            token = client.token(),
            body = body(title = "x".repeat(121), version = null),
        )

        assertEquals(400, response.first)
    }

    @Test
    fun `simulated expired session rejects a valid token`() {
        val token = client().token()

        val expiring = client(
            ServerSimulationSettings(latency = SimulatedLatency.NONE, failure = SimulatedFailure.SESSION_EXPIRED),
        )

        assertEquals(401, expiring.get(path = "/tasks", token = token).first)
    }

    @Test
    fun `simulated expiry happens once, so the next sign in works`() {
        val client = client(
            ServerSimulationSettings(latency = SimulatedLatency.NONE, failure = SimulatedFailure.SESSION_EXPIRED),
        )
        client.get(path = "/tasks", token = client.token())

        assertEquals(200, client.get(path = "/tasks", token = client.token()).first)
    }

    private fun client(
        settings: ServerSimulationSettings = ServerSimulationSettings(latency = SimulatedLatency.NONE),
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            FakeBackendInterceptor(
                store = FakeBackendStore(stateFile, json),
                controls = FakeBackendSimulationControls(settings),
                json = json,
            ),
        )
        .build()

    private fun OkHttpClient.login(email: String, password: String): Pair<Int, String> = execute(
        request(path = "/auth/login", token = null).post("""{"email":"$email","password":"$password"}""".toJsonBody()),
    )

    private fun OkHttpClient.token(): String =
        login(FakeBackendSeed.DEMO_EMAIL, FakeBackendSeed.DEMO_PASSWORD).second.field("token")

    private fun OkHttpClient.get(path: String, token: String?): Pair<Int, String> = execute(request(path, token).get())

    private fun OkHttpClient.put(path: String, token: String?, body: String): Pair<Int, String> =
        execute(request(path, token).put(body.toJsonBody()))

    private fun OkHttpClient.delete(path: String, token: String?): Pair<Int, String> =
        execute(request(path, token).delete())

    private fun request(path: String, token: String?): Request.Builder = Request.Builder()
        .url("$BASE_URL$path")
        .apply { if (token != null) header("Authorization", "Bearer $token") }

    private fun OkHttpClient.execute(request: Request.Builder): Pair<Int, String> =
        newCall(request.build()).execute().use { it.code to it.body.string() }

    private fun body(title: String, version: Int?): String =
        """{"title":"$title","note":"","categoryId":null,"priority":"NORMAL","dueDate":null,""" +
            """"isCompleted":false,"version":$version}"""

    private fun String.toJsonBody(): RequestBody = toRequestBody("application/json".toMediaType())

    private fun String.field(name: String): String =
        json.parseToJsonElement(this).jsonObject[name]?.jsonPrimitive?.content.orEmpty()

    private companion object {
        const val BASE_URL = "https://api.tasks.example"
    }
}
