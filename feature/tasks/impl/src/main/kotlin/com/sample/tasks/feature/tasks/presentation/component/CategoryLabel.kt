package com.sample.tasks.feature.tasks.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.Spacing
import com.sample.tasks.feature.tasks.domain.model.Category
import com.sample.tasks.feature.tasks.domain.model.CategoryColor

@Composable
fun CategoryLabel(category: Category, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryDot(color = category.color)
        Text(text = category.name, style = MaterialTheme.typography.labelMedium)
    }
}

@PreviewLightDark
@Composable
private fun CategoryLabelPreview() {
    AppTheme {
        Surface {
            CategoryLabel(category = Category(id = "work", name = "Work", color = CategoryColor.BLUE))
        }
    }
}
