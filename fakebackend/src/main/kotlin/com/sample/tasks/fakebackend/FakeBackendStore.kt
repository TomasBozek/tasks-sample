package com.sample.tasks.fakebackend

import com.sample.tasks.fakebackend.model.FakeBackendState
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant
import java.time.LocalDate

internal class FakeBackendStore(private val file: File, private val json: Json) {

    private var state: FakeBackendState? = null

    @Synchronized
    fun <T> read(block: (FakeBackendState) -> T): T = block(load())

    @Synchronized
    fun update(transform: (FakeBackendState) -> FakeBackendState) {
        val newState = transform(load())
        state = newState
        file.parentFile?.mkdirs()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(json.encodeToString(newState))
        check(temporary.renameTo(file)) { "Cannot replace ${file.name}" }
    }

    private fun load(): FakeBackendState = state
        ?: (readFile() ?: FakeBackendSeed.createState(today = LocalDate.now(), now = Instant.now()))
            .also { state = it }

    private fun readFile(): FakeBackendState? = try {
        if (file.exists()) json.decodeFromString<FakeBackendState>(file.readText()) else null
    } catch (exception: SerializationException) {
        null
    }
}
