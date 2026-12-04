package com.sample.tasks.feature.auth.domain.usecase

import com.sample.tasks.feature.auth.domain.model.SignInValidation

class ValidateSignInUseCase {

    operator fun invoke(email: String, password: String): SignInValidation = SignInValidation(
        isEmailValid = EMAIL_PATTERN.matches(email),
        isPasswordValid = password.length >= MIN_PASSWORD_LENGTH,
    )

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
        private val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}
