package com.sample.tasks.feature.auth.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sample.tasks.core.domain.dispatcher.DispatcherProvider
import com.sample.tasks.core.domain.error.InternalErrorException
import com.sample.tasks.feature.auth.data.SessionLocalDataSource
import com.sample.tasks.feature.auth.data.model.StoredSession
import com.sample.tasks.feature.auth.data.toStoredSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.Base64

class DataStoreSessionLocalDataSource(
    private val dataStore: DataStore<Preferences>,
    private val tokenCipher: TokenCipher,
    private val dispatcherProvider: DispatcherProvider,
    applicationScope: CoroutineScope,
) : SessionLocalDataSource {

    override val session: SharedFlow<StoredSession?> = dataStore.data
        .map { it.toStoredSession() }
        // Retried, not just caught: this one flow is shared for the whole process, so a caught error would end it
        // and later sign ins would never arrive.
        .retryWhen { exception, attempt ->
            if (exception !is IOException) return@retryWhen false
            Timber.e(exception, "Session cannot be read")
            emit(null)
            // 1 s, 2 s, 4 s and so on up to about a minute, so a broken file is not read every second.
            delay(READ_RETRY_MILLIS shl attempt.coerceAtMost(MAX_RETRY_DOUBLINGS).toInt())
            true
        }
        .flowOn(dispatcherProvider.io)
        .shareIn(applicationScope, SharingStarted.Eagerly, replay = 1)

    override suspend fun saveSession(session: StoredSession) {
        val encrypted = encrypt(session.token)
        mapIoErrors {
            dataStore.edit { preferences ->
                preferences[EMAIL] = session.email
                preferences[TOKEN] = encrypted.ciphertext.toBase64()
                preferences[TOKEN_IV] = encrypted.iv.toBase64()
                preferences.remove(EXPIRED_SESSION_EMAIL)
            }
        }
    }

    override suspend fun clearSession() {
        mapIoErrors { dataStore.edit { it.clear() } }
    }

    override suspend fun clearSessionIfToken(token: String) {
        mapIoErrors {
            dataStore.edit { preferences ->
                val session = preferences.toStoredSession()
                if (session?.token == token) {
                    preferences.clear()
                    preferences[EXPIRED_SESSION_EMAIL] = session.email
                }
            }
        }
    }

    override fun observeExpiredSessionEmail(): Flow<String?> = dataStore.data.map { it[EXPIRED_SESSION_EMAIL] }

    override suspend fun getExpiredSessionEmail(): String? = mapIoErrors {
        dataStore.data.first()[EXPIRED_SESSION_EMAIL]
    }

    private suspend fun encrypt(token: String): EncryptedValue = try {
        withContext(dispatcherProvider.io) { tokenCipher.encrypt(token) }
    } catch (exception: GeneralSecurityException) {
        throw InternalErrorException(cause = exception)
    } catch (exception: ProviderException) {
        throw InternalErrorException(cause = exception)
    }

    private suspend fun <T> mapIoErrors(block: suspend () -> T): T = try {
        block()
    } catch (exception: IOException) {
        throw InternalErrorException(cause = exception)
    }

    private fun Preferences.toStoredSession(): StoredSession? {
        val email = this[EMAIL] ?: return null
        val token = this[TOKEN] ?: return null
        val iv = this[TOKEN_IV] ?: return null

        // The file can outlive its Keystore key. The user is then signed out; only the message is logged.
        return try {
            StoredSession(
                email = email,
                token = tokenCipher.decrypt(EncryptedValue(token.fromBase64(), iv.fromBase64())),
            )
        } catch (exception: GeneralSecurityException) {
            Timber.w("Stored session token cannot be decrypted")
            null
        } catch (exception: ProviderException) {
            Timber.w("Stored session token cannot be decrypted")
            null
        } catch (exception: IllegalArgumentException) {
            Timber.w("Stored session token is malformed")
            null
        }
    }

    private fun ByteArray.toBase64(): String = Base64.getEncoder().encodeToString(this)

    private fun String.fromBase64(): ByteArray = Base64.getDecoder().decode(this)

    private companion object {
        val EMAIL = stringPreferencesKey("email")
        val TOKEN = stringPreferencesKey("token")
        val TOKEN_IV = stringPreferencesKey("token_iv")
        val EXPIRED_SESSION_EMAIL = stringPreferencesKey("expired_session_email")
        const val READ_RETRY_MILLIS = 1_000L
        const val MAX_RETRY_DOUBLINGS = 6L
    }
}
