package com.piodev.habityfit.core.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.piodev.habityfit.R

/** Texto de UI que puede venir de un recurso localizado o de un mensaje dinámico. */
sealed interface UiText {
    data class StringResource(
        @StringRes val resId: Int,
        val args: List<Any> = emptyList()
    ) : UiText

    data class DynamicString(val value: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.StringResource -> if (args.isEmpty()) {
        stringResource(resId)
    } else {
        stringResource(resId, *args.toTypedArray())
    }
    is UiText.DynamicString -> value
}

/** Error de negocio con texto localizable; la UI lo resuelve con [asString]. */
class AppException(val uiText: UiText) : Exception()

fun Throwable.toUiText(): UiText = when (this) {
    is AppException -> uiText
    else -> message?.let { UiText.DynamicString(it) }
        ?: UiText.StringResource(R.string.error_unknown)
}
