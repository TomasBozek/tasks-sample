package com.sample.tasks.core.presentation.component

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.theme.AppTheme

@Composable
fun AppTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    error: String? = null,
    supportingText: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    OutlinedTextField(
        state = state,
        modifier = modifier,
        enabled = isEnabled,
        label = { Text(text = label) },
        leadingIcon = leadingIcon,
        isError = error != null,
        supportingText = supportingText ?: error?.let { { Text(text = it) } },
        lineLimits = lineLimits,
        keyboardOptions = keyboardOptions,
    )
}

@PreviewLightDark
@Composable
private fun AppTextFieldPreview() {
    AppTheme {
        Surface {
            AppTextField(state = TextFieldState("demo@tasks.example"), label = "E-mail")
        }
    }
}

@PreviewLightDark
@Composable
private fun AppTextFieldErrorPreview() {
    AppTheme {
        Surface {
            AppTextField(state = TextFieldState("demo"), label = "E-mail", error = "Enter a valid e-mail")
        }
    }
}
