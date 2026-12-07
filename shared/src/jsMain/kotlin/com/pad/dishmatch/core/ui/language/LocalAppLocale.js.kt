package com.pad.dishmatch.core.ui.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.intl.Locale

actual object LocalAppLocale {
    private val Local = staticCompositionLocalOf { Locale.current }

    actual val current: String
        @Composable get() = Local.current.toString()

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        actualizarLocale(value?.replace('_', '-'))
        return Local.provides(Locale.current)
    }
}

private fun actualizarLocale(value: String?) {
    js(
        """
        if (window.__customLocale !== value) {
            window.__customLocale = value;
            window.dispatchEvent(new Event("languagechange"));
        }
        """
    )
}