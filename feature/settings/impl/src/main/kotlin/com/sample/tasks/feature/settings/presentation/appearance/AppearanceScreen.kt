package com.sample.tasks.feature.settings.presentation.appearance

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppRadioListItem
import com.sample.tasks.core.presentation.component.AppSectionTitle
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.feature.settings.R
import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.settings.domain.model.AppLanguage

@Composable
fun AppearanceScreen(state: AppearanceState, onIntent: (AppearanceIntent) -> Unit) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title_appearance),
                onBackClick = { onIntent(AppearanceIntent.BackClicked) },
            )
        },
        snackbarHost = { SnackbarHost(LocalSnackbarHostState.current) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = ContentWidth.max)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                AppSectionTitle(text = stringResource(R.string.settings_section_theme))
                ThemeMode.entries.forEach { themeMode ->
                    AppRadioListItem(
                        text = stringResource(themeMode.labelRes()),
                        isSelected = state.themeMode == themeMode,
                        onClick = { onIntent(AppearanceIntent.ThemeModeSelected(themeMode)) },
                    )
                }
                AppSectionTitle(text = stringResource(R.string.settings_section_language))
                AppLanguage.entries.forEach { language ->
                    AppRadioListItem(
                        text = stringResource(language.labelRes()),
                        isSelected = state.language == language,
                        onClick = { onIntent(AppearanceIntent.LanguageSelected(language)) },
                    )
                }
            }
        }
    }
}

@StringRes
private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.settings_theme_system
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@StringRes
private fun AppLanguage.labelRes(): Int = when (this) {
    AppLanguage.SYSTEM -> R.string.settings_language_system
    AppLanguage.ENGLISH -> R.string.settings_language_english
    AppLanguage.CZECH -> R.string.settings_language_czech
}

@PreviewLightDark
@Composable
private fun AppearanceScreenPreview() {
    AppTheme {
        AppearanceScreen(state = AppearanceState(), onIntent = {})
    }
}
