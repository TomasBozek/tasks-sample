package com.sample.tasks

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.feature.settings.api.ThemeMode
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.compose.getKoin
import org.koin.compose.koinInject

class MainActivity : AppCompatActivity() {

    private val mainViewModel: MainViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition {
            mainViewModel.startKey.value == null || mainViewModel.themeMode.value == null
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val startKey by mainViewModel.startKey.collectAsStateWithLifecycle()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val koin = getKoin()

            val key = startKey ?: return@setContent
            val isDarkTheme = themeMode?.isDarkTheme() ?: return@setContent

            // The system bars follow the app's theme, which can differ from the system's.
            DisposableEffect(isDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = transparentBarStyle(isDarkTheme),
                    navigationBarStyle = transparentBarStyle(isDarkTheme),
                )
                onDispose {}
            }

            AppTheme(isDarkTheme = isDarkTheme) {
                CompositionLocalProvider(LocalSnackbarHostState provides remember { SnackbarHostState() }) {
                    TasksApp(
                        startKey = key,
                        entryProviderInstallers = remember { koin.getAll() },
                        analytics = koinInject(),
                    )
                }
            }
        }
    }
}

private fun transparentBarStyle(isDarkTheme: Boolean): SystemBarStyle = SystemBarStyle.auto(
    lightScrim = Color.TRANSPARENT,
    darkScrim = Color.TRANSPARENT,
    detectDarkMode = { isDarkTheme },
)

@Composable
private fun ThemeMode.isDarkTheme(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
