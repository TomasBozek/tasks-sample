package com.sample.tasks.core.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.sample.tasks.core.presentation.R

// The styles the app uses need only these two weights.
private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
)

// The Material 3 type scale with its sizes unchanged, set in Inter.
internal val AppTypography = Typography(fontFamily = Inter)
