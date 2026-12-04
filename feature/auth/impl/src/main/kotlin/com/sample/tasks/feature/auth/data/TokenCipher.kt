package com.sample.tasks.feature.auth.data

interface TokenCipher {
    fun encrypt(plainText: String): EncryptedValue

    fun decrypt(value: EncryptedValue): String
}
