package com.sample.tasks

import com.sample.tasks.core.domain.result.DataResult
import com.sample.tasks.core.testing.MainDispatcherRule
import com.sample.tasks.feature.auth.api.Session
import com.sample.tasks.feature.settings.api.Settings
import com.sample.tasks.feature.settings.api.SettingsRepository
import com.sample.tasks.feature.settings.api.ThemeMode
import com.sample.tasks.feature.tasks.api.TaskSyncStarter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val onboardingRepository = FakeOnboardingRepository().apply { isFinished.value = true }
    private val sessionRepository = FakeSessionRepository()
    private val taskSyncStarter = FakeTaskSyncStarter()

    @Test
    fun `sync starts when the app opens with a session`() {
        sessionRepository.session.value = Session(email = "demo@tasks.example")

        createViewModel()

        assertEquals(1, taskSyncStarter.startCount)
    }

    @Test
    fun `sync does not start on the sign-in screen`() {
        createViewModel()

        assertEquals(0, taskSyncStarter.startCount)
    }

    @Test
    fun `sync starts again after every sign in`() {
        createViewModel()

        sessionRepository.session.value = Session(email = "demo@tasks.example")
        sessionRepository.session.value = null
        sessionRepository.session.value = Session(email = "demo@tasks.example")

        assertEquals(2, taskSyncStarter.startCount)
    }

    private fun createViewModel() = MainViewModel(
        observeStartKeyUseCase = ObserveStartKeyUseCase(onboardingRepository, sessionRepository),
        settingsRepository = FakeSettingsRepository(),
        taskSyncStarter = taskSyncStarter,
    )

    private class FakeTaskSyncStarter : TaskSyncStarter {
        var startCount = 0

        override suspend fun startSync() {
            startCount++
        }
    }

    private class FakeSettingsRepository : SettingsRepository {
        override fun observeSettings(): Flow<Settings> = flowOf(Settings())

        override suspend fun saveThemeMode(themeMode: ThemeMode): DataResult<Unit> = DataResult.Success(Unit)
    }
}
