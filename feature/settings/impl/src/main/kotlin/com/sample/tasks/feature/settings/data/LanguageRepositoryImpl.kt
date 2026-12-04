package com.sample.tasks.feature.settings.data

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.sample.tasks.feature.settings.domain.LanguageRepository
import com.sample.tasks.feature.settings.domain.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onStart

// Read on every collection: on Android 13 and later the language can also change in the system settings.
class LanguageRepositoryImpl : LanguageRepository {

    private val selectedLanguage = MutableSharedFlow<AppLanguage>(extraBufferCapacity = 1)

    override fun observeLanguage(): Flow<AppLanguage> = selectedLanguage.onStart { emit(currentLanguage()) }

    override fun setLanguage(language: AppLanguage) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
        selectedLanguage.tryEmit(language)
    }

    private fun currentLanguage(): AppLanguage {
        val tag = AppCompatDelegate.getApplicationLocales().get(0)?.language
        return AppLanguage.entries.find { it.tag == tag } ?: AppLanguage.SYSTEM
    }
}
