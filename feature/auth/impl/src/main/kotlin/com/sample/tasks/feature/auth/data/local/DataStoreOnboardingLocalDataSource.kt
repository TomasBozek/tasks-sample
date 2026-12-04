package com.sample.tasks.feature.auth.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.feature.auth.data.OnboardingLocalDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStoreOnboardingLocalDataSource(private val dataStore: DataStore<Preferences>) : OnboardingLocalDataSource {

    override fun observeIsOnboardingFinished(): Flow<Boolean> = dataStore.data.map { it[IS_FINISHED] ?: false }

    override suspend fun saveOnboardingFinished() {
        try {
            dataStore.edit { it[IS_FINISHED] = true }
        } catch (exception: IOException) {
            throw InternalErrorException(cause = exception)
        }
    }

    private companion object {
        val IS_FINISHED = booleanPreferencesKey("is_finished")
    }
}
