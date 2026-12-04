package com.sample.tasks.fakebackend

import com.sample.tasks.fakebackend.model.ErrorBody
import com.sample.tasks.fakebackend.model.LoginRequestBody
import com.sample.tasks.fakebackend.model.LoginResponseBody
import com.sample.tasks.fakebackend.model.ServerTask
import com.sample.tasks.fakebackend.model.TaskUpsertBody
import com.sample.tasks.feature.devtools.api.SimulatedFailure
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.net.UnknownHostException
import java.time.Instant
import java.util.UUID

internal class FakeBackendInterceptor(
    private val store: FakeBackendStore,
    private val controls: FakeBackendSimulationControls,
    private val json: Json,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val settings = controls.current.value
        Thread.sleep(settings.latency.millis)

        return when (settings.failure) {
            SimulatedFailure.NONE -> route(request)

            SimulatedFailure.NO_CONNECTION -> throw UnknownHostException("Simulated: no connection")

            SimulatedFailure.SERVER_ERROR -> request.error(
                code = 500,
                errorCode = "server_error",
                message = "Simulated server error",
            )

            // One-off, like a real expiry: otherwise the next sign in would expire at once as well.
            SimulatedFailure.SESSION_EXPIRED -> {
                if (request.header("Authorization") != null) {
                    store.update { it.copy(sessions = emptyMap()) }
                    controls.setFailure(SimulatedFailure.NONE)
                }
                route(request)
            }
        }
    }

    private fun route(request: Request): Response {
        val segments = request.url.pathSegments
        val method = request.method
        if (method == "POST" && segments == listOf("auth", "login")) return login(request)

        val token = sessionToken(request)
            ?: return request.error(code = 401, errorCode = "unauthorized", message = "Missing or invalid token")

        return when {
            method == "GET" && segments == listOf("tasks") ->
                request.respond(200, json.encodeToString(store.read { it.tasks }))

            method == "PUT" && segments.size == 2 && segments[0] == "tasks" ->
                putTask(request, taskId = segments[1], token = token)

            method == "DELETE" && segments.size == 2 && segments[0] == "tasks" ->
                deleteTask(request, taskId = segments[1], token = token)

            method == "GET" && segments == listOf("categories") ->
                request.respond(200, json.encodeToString(store.read { it.categories }))

            method == "GET" && segments == listOf("config") ->
                request.respond(200, json.encodeToString(FakeBackendSeed.config))

            else -> request.error(
                code = 404,
                errorCode = "not_found",
                message = "No endpoint for $method ${request.url.encodedPath}",
            )
        }
    }

    private fun login(request: Request): Response {
        val body = json.decodeFromString<LoginRequestBody>(request.bodyText())
        store.read { state -> state.users.find { it.email == body.email && it.password == body.password } }
            ?: return request.error(code = 401, errorCode = "invalid_credentials", message = "Wrong e-mail or password")

        val token = UUID.randomUUID().toString()
        store.update { it.copy(sessions = it.sessions + (token to body.email)) }
        return request.respond(200, json.encodeToString(LoginResponseBody(token = token, email = body.email)))
    }

    private fun putTask(request: Request, taskId: String, token: String): Response {
        val body = json.decodeFromString<TaskUpsertBody>(request.bodyText())
        if (body.title.isBlank() || body.title.length > FakeBackendSeed.config.maxTitleLength) {
            return request.error(code = 400, errorCode = "invalid_title", message = "The title is empty or too long")
        }

        synchronized(store) {
            val existing = store.read { state -> state.tasks.find { it.id == taskId } }
            if (existing != null && isConflict(existing, baseVersion = body.version, token = token)) {
                return request.respond(409, json.encodeToString(existing))
            }

            val stored = ServerTask(
                id = taskId,
                title = body.title,
                note = body.note,
                categoryId = body.categoryId,
                priority = body.priority,
                dueDate = body.dueDate,
                isCompleted = body.isCompleted,
                updatedAt = Instant.now().toString(),
                version = (existing?.version ?: 0) + 1,
            )
            store.update { state ->
                state.copy(
                    tasks = state.tasks.filterNot { it.id == taskId } + stored,
                    taskWriters = state.taskWriters + (taskId to token),
                )
            }
            return request.respond(200, json.encodeToString(stored))
        }
    }

    private fun deleteTask(request: Request, taskId: String, token: String): Response {
        synchronized(store) {
            val existing = store.read { state -> state.tasks.find { it.id == taskId } }
                ?: return request.error(code = 404, errorCode = "not_found", message = "Task $taskId does not exist")

            val baseVersion = request.url.queryParameter("version")?.toIntOrNull()
            if (isConflict(existing, baseVersion = baseVersion, token = token)) {
                return request.respond(409, json.encodeToString(existing))
            }

            store.update { state ->
                state.copy(tasks = state.tasks.filterNot { it.id == taskId }, taskWriters = state.taskWriters - taskId)
            }
            return request.respond(204, "")
        }
    }

    // A write based on an older version is a conflict, unless the same session wrote the current version.
    // Then the response to that write was lost, and the client continues from the version it sent.
    private fun isConflict(existing: ServerTask, baseVersion: Int?, token: String): Boolean =
        existing.version != baseVersion && store.read { it.taskWriters[existing.id] } != token

    private fun sessionToken(request: Request): String? {
        val token = request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        return token.takeIf { store.read { state -> token in state.sessions } }
    }

    private fun Request.bodyText(): String = Buffer().also { body?.writeTo(it) }.readUtf8()

    private fun Request.error(code: Int, errorCode: String, message: String): Response =
        respond(code, json.encodeToString(ErrorBody(code = errorCode, message = message)))

    private fun Request.respond(code: Int, body: String): Response = Response.Builder()
        .request(this)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message(if (code < 400) "OK" else "Error")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()
}
