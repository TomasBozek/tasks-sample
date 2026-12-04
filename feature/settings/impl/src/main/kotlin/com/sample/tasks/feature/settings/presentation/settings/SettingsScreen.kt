package com.sample.tasks.feature.settings.presentation.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.component.AppDialog
import com.sample.tasks.core.presentation.component.AppTopBar
import com.sample.tasks.core.presentation.snackbar.LocalSnackbarHostState
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.ContentWidth
import com.sample.tasks.feature.settings.R
import com.sample.tasks.core.presentation.R as CoreR

@Composable
fun SettingsScreen(state: SettingsState, onIntent: (SettingsIntent) -> Unit) {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.settings_title_settings)) },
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
                ListItem(
                    leadingContent = { Icon(imageVector = Icons.Outlined.AccountCircle, contentDescription = null) },
                    supportingContent = { Text(text = state.email.orEmpty()) },
                ) {
                    Text(text = stringResource(R.string.settings_label_account))
                }
                HorizontalDivider()
                SettingsItem(
                    icon = Icons.Outlined.Palette,
                    text = stringResource(R.string.settings_title_appearance),
                    onClick = { onIntent(SettingsIntent.AppearanceClicked) },
                )
                SettingsItem(
                    icon = Icons.Outlined.Build,
                    text = stringResource(R.string.settings_label_devtools),
                    onClick = { onIntent(SettingsIntent.DevToolsClicked) },
                )
                SettingsItem(
                    icon = Icons.Outlined.Info,
                    text = stringResource(R.string.settings_title_about),
                    onClick = { onIntent(SettingsIntent.AboutClicked) },
                )
                HorizontalDivider()
                ListItem(
                    modifier = Modifier.clickable(enabled = !state.isSigningOut) {
                        onIntent(SettingsIntent.SignOutClicked)
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                ) {
                    Text(
                        text = stringResource(R.string.settings_button_sign_out),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (state.showSignOutDialog) {
        AppDialog(
            title = stringResource(R.string.settings_dialog_sign_out_title),
            text = if (state.hasUnsentChanges) stringResource(R.string.settings_dialog_sign_out_text) else null,
            confirmText = stringResource(R.string.settings_button_sign_out),
            dismissText = stringResource(CoreR.string.common_button_cancel),
            onConfirm = { onIntent(SettingsIntent.SignOutConfirmed) },
            onDismiss = { onIntent(SettingsIntent.SignOutDismissed) },
        )
    }
}

@Composable
private fun SettingsItem(icon: ImageVector, text: String, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { Icon(imageVector = icon, contentDescription = null) },
    ) {
        Text(text = text)
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    AppTheme {
        SettingsScreen(state = SettingsState(email = "demo@tasks.example"), onIntent = {})
    }
}
