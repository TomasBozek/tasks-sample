package com.sample.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import com.sample.tasks.feature.settings.api.SettingsRepository
import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.tasks.api.TaskSyncStarter
import com.sample.tasks.tabs.TabsKey
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    observeStartKeyUseCase: ObserveStartKeyUseCase,
    settingsRepository: SettingsRepository,
    private val taskSyncStarter: TaskSyncStarter,
) : ViewModel() {

    // Both start eagerly: the splash screen reads their values before anything collects them.
    val startKey: StateFlow<NavKey?> = observeStartKeyUseCase()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Null until loaded, so the splash screen stays and a wrong theme never flashes.
    val themeMode: StateFlow<ThemeMode?> = settingsRepository.observeSettings()
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        // Collected here because it is a side effect, not State: a sync starts whenever the tabs are shown,
        // which is on app start with a session and after every sign in.
        viewModelScope.launch {
            startKey.filter { it == TabsKey }.collect { taskSyncStarter.startSync() }
        }
    }
}
