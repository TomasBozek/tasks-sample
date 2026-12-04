package com.sample.tasks.feature.settings.presentation.about

import androidx.lifecycle.viewModelScope
import com.sample.tasks.core.domain.appinfo.AppInfo
import com.sample.tasks.core.presentation.mvi.MviViewModel
import com.sample.tasks.feature.settings.api.RemoteConfigRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class AboutViewModel(appInfo: AppInfo, remoteConfigRepository: RemoteConfigRepository) :
    MviViewModel<AboutState, AboutIntent, AboutEffect>(AboutState(versionName = appInfo.versionName)) {

    override val state: StateFlow<AboutState> = combine(
        localState,
        remoteConfigRepository.observeConfig(),
    ) { local, config ->
        local.copy(supportUrl = config.supportUrl)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    override fun onIntent(intent: AboutIntent) {
        when (intent) {
            AboutIntent.SupportClicked -> sendEffect(AboutEffect.OpenUrl(state.value.supportUrl))
            AboutIntent.BackClicked -> sendEffect(AboutEffect.NavigateUp)
        }
    }
}
