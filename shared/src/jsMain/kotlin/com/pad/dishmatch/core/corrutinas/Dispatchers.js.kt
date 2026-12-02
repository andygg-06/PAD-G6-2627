package com.pad.dishmatch.core.corrutinas

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * El navegador ejecuta JavaScript en un solo hilo, así que Dispatchers.IO no
 * existe aquí. Default es el único que hay, y basta: lo que guardamos son unas
 * pocas preferencias.
 */
actual val dispatcherDeEntradaSalida: CoroutineDispatcher = Dispatchers.Default
