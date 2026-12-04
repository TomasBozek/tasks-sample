package com.sample.tasks.feature.settings.data

import app.cash.turbine.test
import com.sample.tasks.core.domain.error.NoConnectionException
import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.settings.data.local.InMemoryRemoteConfigLocalDataSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

class RemoteConfigRepositoryImplTest {

    private val serverConfig = RemoteConfig(maxTitleLength = 80, supportUrl = "https://help")
    private val remote = FakeRemoteConfigRemoteDataSource(serverConfig)
    private val clock = MutableClock()
    private val repository = RemoteConfigRepositoryImpl(
        remoteConfigRemoteDataSource = remote,
        remoteConfigLocalDataSource = InMemoryRemoteConfigLocalDataSource(),
        clock = clock,
    )

    @Test
    fun `defaults come first, then the server configuration`() = runTest {
        repository.observeConfig().test {
            assertEquals(RemoteConfig.DEFAULT, awaitItem())
            assertEquals(serverConfig, awaitItem())
        }
    }

    @Test
    fun `a second observer gets the configuration without a second request`() = runTest {
        repository.observeConfig().first { it == serverConfig }

        assertEquals(serverConfig, repository.observeConfig().first { it == serverConfig })
        assertEquals(1, remote.requestCount)
    }

    @Test
    fun `defaults stay when the server cannot be reached`() = runTest {
        remote.failure = NoConnectionException()

        repository.observeConfig().test {
            assertEquals(RemoteConfig.DEFAULT, awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun `configuration older than an hour is loaded again`() = runTest {
        repository.observeConfig().first { it == serverConfig }

        clock.advance(Duration.ofMinutes(61))
        repository.observeConfig().test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        assertEquals(2, remote.requestCount)
    }

    private class FakeRemoteConfigRemoteDataSource(private val config: RemoteConfig) : RemoteConfigRemoteDataSource {
        var requestCount = 0
        var failure: Exception? = null

        override suspend fun fetchConfig(): RemoteConfig {
            requestCount++
            failure?.let { throw it }
            return config
        }
    }

    private class MutableClock : Clock() {
        private var now = Instant.parse("2026-11-29T10:00:00Z")

        fun advance(duration: Duration) {
            now += duration
        }

        override fun instant(): Instant = now

        override fun getZone(): ZoneId = ZoneId.of("UTC")

        override fun withZone(zone: ZoneId): Clock = this
    }
}
