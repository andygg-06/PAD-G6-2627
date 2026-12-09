package com.pad.dishmatch.core.ui.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue

// Proveedor multiplataforma del idioma activo en la interfaz (expect/actual por plataforma)
expect object LocalAppLocale {
    val current: String
        @Composable get
    @Composable
    infix fun provides(value: String?): ProvidedValue<*>
}
