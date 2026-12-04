package com.sample.tasks.feature.auth.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.sample.tasks.core.testing.FakeDispatcherProvider
import com.sample.tasks.feature.auth.data.model.StoredSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.security.KeyStoreException

class DataStoreSessionLocalDataSourceTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private val tokenCipher = FakeTokenCipher()
    private val session = StoredSession(email = "demo@tasks.example", token = "secret-token")

    @Test
    fun `the token is stored encrypted and read back`() = runTest {
        val dataStore = dataStore()
        val source = source(dataStore)

        source.saveSession(session)

        assertEquals(session, source.session.first { it != null })
        assertFalse(dataStore.data.first().asMap().values.any { session.token in it.toString() })
    }

    @Test
    fun `a token that cannot be decrypted reads as no session`() = runTest {
        val dataStore = dataStore()
        source(dataStore).saveSession(session)
        tokenCipher.isKeyMissing = true

        val restored = source(dataStore)

        assertNull(restored.session.first())
    }

    @Test
    fun `a session ended by its own token leaves only the e-mail`() = runTest {
        val source = source(dataStore())
        source.saveSession(session)

        source.clearSessionIfToken(session.token)

        assertNull(source.session.first { it == null })
        assertEquals(session.email, source.getExpiredSessionEmail())
    }

    @Test
    fun `a 401 for an older token does not end the current session`() = runTest {
        val source = source(dataStore())
        source.saveSession(session)

        source.clearSessionIfToken("older-token")

        assertEquals(session, source.session.first { it != null })
        assertNull(source.getExpiredSessionEmail())
    }

    private fun TestScope.dataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
    ) { File(temporaryFolder.root, "session.preferences_pb") }

    private fun TestScope.source(dataStore: DataStore<Preferences>) = DataStoreSessionLocalDataSource(
        dataStore = dataStore,
        tokenCipher = tokenCipher,
        dispatcherProvider = FakeDispatcherProvider(StandardTestDispatcher(testScheduler)),
        applicationScope = backgroundScope,
    )

    // Reverses the text, which is enough to tell stored bytes from the token.
    private class FakeTokenCipher : TokenCipher {
        var isKeyMissing = false

        override fun encrypt(plainText: String): EncryptedValue =
            EncryptedValue(ciphertext = plainText.reversed().toByteArray(), iv = byteArrayOf(1))

        override fun decrypt(value: EncryptedValue): String {
            if (isKeyMissing) throw KeyStoreException("Session token key is missing")
            return String(value.ciphertext).reversed()
        }
    }
}
