package com.sample.tasks.feature.settings.domain

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    fun observeLanguage(): Flow<AppLanguage>

    fun setLanguage(language: AppLanguage)
}
