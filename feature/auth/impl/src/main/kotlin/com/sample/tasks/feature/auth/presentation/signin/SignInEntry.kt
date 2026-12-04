package com.sample.tasks.feature.auth.presentation.signin

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.feature.auth.api.SignInKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.signInEntry() {
    entry<SignInKey> {
        val viewModel: SignInViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        SignInScreen(state = state, onIntent = viewModel::onIntent)
    }
}
