package com.sample.tasks.feature.auth.data.local

interface TokenCipher {
    fun encrypt(plainText: String): EncryptedValue

    fun decrypt(value: EncryptedValue): String
}
