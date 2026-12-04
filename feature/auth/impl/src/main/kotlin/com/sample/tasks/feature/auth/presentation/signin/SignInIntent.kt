package com.sample.tasks.feature.auth.presentation.signin

sealed interface SignInIntent {
    data object SignInClicked : SignInIntent
}
