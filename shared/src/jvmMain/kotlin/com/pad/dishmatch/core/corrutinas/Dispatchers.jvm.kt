package com.pad.dishmatch.core.corrutinas

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/** En escritorio vale lo mismo que en Android: IO. */
actual val dispatcherDeEntradaSalida: CoroutineDispatcher = Dispatchers.IO
