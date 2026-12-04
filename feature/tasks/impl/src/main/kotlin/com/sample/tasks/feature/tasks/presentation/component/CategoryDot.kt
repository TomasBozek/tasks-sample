package com.sample.tasks.feature.tasks.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import com.sample.tasks.core.presentation.theme.AccentColor
import com.sample.tasks.core.presentation.theme.AppTheme
import com.sample.tasks.core.presentation.theme.DotSize
import com.sample.tasks.feature.tasks.domain.model.CategoryColor

@Composable
fun CategoryDot(color: CategoryColor, modifier: Modifier = Modifier, size: Dp = DotSize.small) {
    Box(
        modifier = modifier
            .size(size)
            .background(color = color.toAccentColor().color(), shape = CircleShape),
    )
}

private fun CategoryColor.toAccentColor(): AccentColor = when (this) {
    CategoryColor.RED -> AccentColor.RED
    CategoryColor.ORANGE -> AccentColor.ORANGE
    CategoryColor.YELLOW -> AccentColor.YELLOW
    CategoryColor.GREEN -> AccentColor.GREEN
    CategoryColor.TEAL -> AccentColor.TEAL
    CategoryColor.BLUE -> AccentColor.BLUE
    CategoryColor.PURPLE -> AccentColor.PURPLE
    CategoryColor.PINK -> AccentColor.PINK
}

@PreviewLightDark
@Composable
private fun CategoryDotPreview() {
    AppTheme {
        Surface {
            CategoryDot(color = CategoryColor.GREEN)
        }
    }
}
