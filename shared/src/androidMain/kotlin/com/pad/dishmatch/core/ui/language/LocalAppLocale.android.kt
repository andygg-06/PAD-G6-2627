package com.pad.dishmatch.core.ui.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

actual object LocalAppLocale {
    private var default: Locale? = null

    actual val current: String
        @Composable get() = LocalLocale.current.platformLocale.toString()

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val configuration = LocalConfiguration.current
        if (default == null) default = LocalLocale.current.platformLocale
        val nuevo = if (value == null) default!! else Locale.forLanguageTag(value)
        Locale.setDefault(nuevo)
        configuration.setLocale(nuevo)
        val resources = LocalContext.current.resources
        resources.updateConfiguration(configuration, resources.displayMetrics)
        return LocalConfiguration.provides(configuration)
    }
}