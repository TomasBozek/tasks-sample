package com.sample.tasks.feature.auth.domain.model

data class SignInValidation(val isEmailValid: Boolean, val isPasswordValid: Boolean) {
    val isValid: Boolean get() = isEmailValid && isPasswordValid
}
