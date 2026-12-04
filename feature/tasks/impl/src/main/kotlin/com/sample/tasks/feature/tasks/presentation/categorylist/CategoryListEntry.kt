package com.sample.tasks.feature.tasks.presentation.categorylist

import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.core.presentation.mvi.EffectCollector
import com.sample.tasks.core.presentation.navigation.Navigator
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.text.asString
import com.sample.tasks.feature.tasks.api.CategoryListKey
import com.sample.tasks.feature.tasks.presentation.categorydetail.CategoryDetailKey
import org.koin.compose.viewmodel.koinViewModel

fun EntryProviderScope<NavKey>.categoryListEntry(navigator: Navigator) {
    entry<CategoryListKey> {
        val viewModel: CategoryListViewModel = koinViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        CategoryListScreen(state = state, onIntent = viewModel::onIntent)

        EffectCollector(viewModel.effect) { effect ->
            when (effect) {
                is CategoryListEffect.NavigateToCategoryDetail -> navigator.navigate(
                    CategoryDetailKey(effect.categoryId),
                )

                is CategoryListEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(resources))
            }
        }
    }
}
