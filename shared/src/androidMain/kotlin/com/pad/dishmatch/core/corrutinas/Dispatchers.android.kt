package com.pad.dishmatch.core.corrutinas

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** En Android hay hilos de sobra para esperar al disco: IO, como pide el tema 9. */
actual val dispatcherDeEntradaSalida: CoroutineDispatcher = Dispatchers.IO
