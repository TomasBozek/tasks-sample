package com.sample.tasks.core.presentation.component

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.sample.tasks.core.presentation.theme.AppTheme

@Composable
fun AppButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, isLoading: Boolean = false) {
    Button(
        onClick = onClick,
        // The label is not drawn while loading, so it is kept for accessibility services.
        modifier = modifier.semantics { if (isLoading) contentDescription = text },
        enabled = !isLoading,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = LocalContentColor.current,
                strokeWidth = 2.dp,
            )
        } else {
            Text(text = text)
        }
    }
}

@PreviewLightDark
@Composable
private fun AppButtonPreview() {
    AppTheme {
        AppButton(text = "Save", onClick = {})
    }
}

@PreviewLightDark
@Composable
private fun AppButtonLoadingPreview() {
    AppTheme {
        AppButton(text = "Save", onClick = {}, isLoading = true)
    }
}
