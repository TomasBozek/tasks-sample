package com.sample.tasks.feature.devtools.presentation.devtools

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppRadioListItem
import com.sample.tasks.core.presentation.component.AppSectionTitle
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.devtools.R
import com.sample.tasks.feature.devtools.api.SimulatedFailure
import com.sample.tasks.feature.devtools.api.SimulatedLatency

@Composable
fun DevToolsScreen(state: DevToolsState, onIntent: (DevToolsIntent) -> Unit) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = stringResource(R.string.devtools_title_devtools),
                onBackClick = { onIntent(DevToolsIntent.BackClicked) },
            )
        },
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
                Text(
                    text = stringResource(R.string.devtools_text_intro),
                    modifier = Modifier.padding(start = Spacing.medium, top = Spacing.medium, end = Spacing.medium),
                    style = MaterialTheme.typography.bodyMedium,
                )
                AppSectionTitle(text = stringResource(R.string.devtools_section_latency))
                SimulatedLatency.entries.forEach { latency ->
                    AppRadioListItem(
                        text = stringResource(latency.labelRes()),
                        isSelected = state.settings.latency == latency,
                        onClick = { onIntent(DevToolsIntent.LatencySelected(latency)) },
                    )
                }
                AppSectionTitle(text = stringResource(R.string.devtools_section_failure))
                SimulatedFailure.entries.forEach { failure ->
                    AppRadioListItem(
                        text = stringResource(failure.labelRes()),
                        isSelected = state.settings.failure == failure,
                        onClick = { onIntent(DevToolsIntent.FailureSelected(failure)) },
                    )
                }
            }
        }
    }
}

@StringRes
private fun SimulatedLatency.labelRes(): Int = when (this) {
    SimulatedLatency.NONE -> R.string.devtools_latency_none
    SimulatedLatency.SHORT -> R.string.devtools_latency_short
    SimulatedLatency.LONG -> R.string.devtools_latency_long
}

@StringRes
private fun SimulatedFailure.labelRes(): Int = when (this) {
    SimulatedFailure.NONE -> R.string.devtools_failure_none
    SimulatedFailure.NO_CONNECTION -> R.string.devtools_failure_no_connection
    SimulatedFailure.SERVER_ERROR -> R.string.devtools_failure_server_error
    SimulatedFailure.SESSION_EXPIRED -> R.string.devtools_failure_session_expired
}

@PreviewLightDark
@Composable
private fun DevToolsScreenPreview() {
    AppTheme {
        DevToolsScreen(state = DevToolsState(), onIntent = {})
    }
}
