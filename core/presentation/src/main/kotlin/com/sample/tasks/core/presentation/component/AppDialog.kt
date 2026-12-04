package com.sample.tasks.core.presentation.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.theme.AppTheme

@Composable
fun AppDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    confirmText: String? = null,
    dismissText: String? = null,
    onConfirm: () -> Unit = {},
    content: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        title = { Text(text = title) },
        text = content ?: text?.let { { Text(text = it) } },
        confirmButton = {
            confirmText?.let { TextButton(onClick = onConfirm) { Text(text = it) } }
        },
        dismissButton = dismissText?.let {
            { TextButton(onClick = onDismiss) { Text(text = it) } }
        },
    )
}

@PreviewLightDark
@Composable
private fun AppDialogPreview() {
    AppTheme {
        AppDialog(
            title = "Delete task?",
            text = "The task will be deleted on all your devices.",
            confirmText = "Delete",
            dismissText = "Cancel",
            onConfirm = {},
            onDismiss = {},
        )
    }
}
