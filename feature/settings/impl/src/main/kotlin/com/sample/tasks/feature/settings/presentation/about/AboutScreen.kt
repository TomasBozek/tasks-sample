package com.sample.tasks.feature.settings.presentation.about

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.feature.settings.R

@Composable
fun AboutScreen(state: AboutState, onIntent: (AboutIntent) -> Unit) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.settings_title_about),
                onBackClick = { onIntent(AboutIntent.BackClicked) },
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
                    .fillMaxWidth(),
            ) {
                ListItem(supportingContent = { Text(text = state.versionName) }) {
                    Text(text = stringResource(R.string.settings_label_version))
                }
                ListItem(
                    modifier = Modifier.clickable { onIntent(AboutIntent.SupportClicked) },
                    supportingContent = { Text(text = state.supportUrl) },
                ) {
                    Text(text = stringResource(R.string.settings_label_support))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AboutScreenPreview() {
    AppTheme {
        AboutScreen(state = AboutState(versionName = "1.0"), onIntent = {})
    }
}
