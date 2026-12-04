package com.sample.tasks.feature.settings.data

import com.sample.tasks.core.domain.result.resultOf
import com.sample.tasks.feature.settings.api.RemoteConfig
import com.sample.tasks.feature.settings.api.RemoteConfigRepository
import com.sample.tasks.feature.settings.data.model.CachedRemoteConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import java.time.Duration

class RemoteConfigRepositoryImpl(
    private val remoteConfigRemoteDataSource: RemoteConfigRemoteDataSource,
    private val remoteConfigLocalDataSource: RemoteConfigLocalDataSource,
    private val clock: Clock,
) : RemoteConfigRepository {

    private val refreshMutex = Mutex()

    override fun observeConfig(): Flow<RemoteConfig> = channelFlow {
        launch { refreshIfStale() }
        remoteConfigLocalDataSource.observeConfig().collect { send(it?.config ?: RemoteConfig.DEFAULT) }
    }.distinctUntilChanged()

    private suspend fun refreshIfStale() {
        refreshMutex.withLock {
            val cached = remoteConfigLocalDataSource.observeConfig().first()
            if (cached != null && Duration.between(cached.fetchedAt, clock.instant()) < MAX_AGE) return

            // The result is not used: after a failed fetch the defaults stay and the next observer tries again.
            resultOf {
                val config = remoteConfigRemoteDataSource.fetchConfig()
                remoteConfigLocalDataSource.saveConfig(CachedRemoteConfig(config, fetchedAt = clock.instant()))
            }
        }
    }

    private companion object {
        val MAX_AGE: Duration = Duration.ofHours(1)
    }
}
