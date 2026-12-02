package com.pad.dishmatch.core.corrutinas

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** Misma razón que en js: un solo hilo, así que Default. */
actual val dispatcherDeEntradaSalida: CoroutineDispatcher = Dispatchers.Default
