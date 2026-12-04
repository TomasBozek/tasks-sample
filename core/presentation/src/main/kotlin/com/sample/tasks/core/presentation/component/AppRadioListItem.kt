package com.sample.tasks.core.presentation.component

import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.theme.AppTheme

@Composable
fun AppRadioListItem(text: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppRadioListItem(isSelected = isSelected, onClick = onClick, modifier = modifier) {
        Text(text = text)
    }
}

@Composable
fun AppRadioListItem(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit,
) {
    ListItem(
        modifier = modifier.selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton),
        leadingContent = { RadioButton(selected = isSelected, onClick = null) },
    ) {
        label()
    }
}

@PreviewLightDark
@Composable
private fun AppRadioListItemPreview() {
    AppTheme {
        AppRadioListItem(text = "Follow system", isSelected = true, onClick = {})
    }
}
