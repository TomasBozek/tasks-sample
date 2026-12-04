package com.sample.tasks.feature.auth.domain.usecase

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateSignInUseCaseTest {

    private val validateSignInUseCase = ValidateSignInUseCase()

    @Test
    fun `valid e-mail and password pass`() {
        assertTrue(validateSignInUseCase("demo@tasks.example", "tasks1234").isValid)
    }

    @Test
    fun `e-mail without at sign or domain fails`() {
        assertFalse(validateSignInUseCase("demo", "tasks1234").isEmailValid)
        assertFalse(validateSignInUseCase("demo@tasks", "tasks1234").isEmailValid)
        assertFalse(validateSignInUseCase("de mo@tasks.example", "tasks1234").isEmailValid)
    }

    @Test
    fun `password shorter than eight characters fails`() {
        assertFalse(validateSignInUseCase("demo@tasks.example", "short12").isPasswordValid)
        assertTrue(validateSignInUseCase("demo@tasks.example", "exactly8").isPasswordValid)
    }
}
