package com.sample.tasks.feature.settings.presentation.appearance

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.presentation.error.toUiText
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.settings.api.SettingsRepository
import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.settings.domain.LanguageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppearanceViewModel(
    private val settingsRepository: SettingsRepository,
    private val languageRepository: LanguageRepository,
) : MviViewModel<AppearanceState, AppearanceIntent, AppearanceEffect>(AppearanceState()) {

    override val state: StateFlow<AppearanceState> = combine(
        localState,
        settingsRepository.observeSettings(),
        languageRepository.observeLanguage(),
    ) { local, settings, language ->
        local.copy(themeMode = settings.themeMode, language = language)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: AppearanceIntent) {
        when (intent) {
            is AppearanceIntent.ThemeModeSelected -> saveThemeMode(intent.themeMode)
            is AppearanceIntent.LanguageSelected -> languageRepository.setLanguage(intent.language)
            AppearanceIntent.BackClicked -> sendEffect(AppearanceEffect.NavigateUp)
        }
    }

    private fun saveThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            val result = settingsRepository.saveThemeMode(themeMode)
            if (result is DataResult.Error) sendEffect(AppearanceEffect.ShowMessage(result.exception.toUiText()))
        }
    }
}
