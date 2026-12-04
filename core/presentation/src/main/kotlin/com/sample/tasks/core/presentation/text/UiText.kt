package com.sample.tasks.core.presentation.text

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

sealed interface UiText {
    data class Resource(@param:StringRes val resId: Int, val args: List<Any> = emptyList()) : UiText

    // The quantity selects the plural form and is also the text's first argument.
    data class Plural(@param:PluralsRes val resId: Int, val quantity: Int) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Resource -> stringResource(resId, *args.toTypedArray())
    is UiText.Plural -> pluralStringResource(resId, quantity, quantity)
}

fun UiText.asString(resources: Resources): String = when (this) {
    is UiText.Resource -> resources.getString(resId, *args.toTypedArray())
    is UiText.Plural -> resources.getQuantityString(resId, quantity, quantity)
}
