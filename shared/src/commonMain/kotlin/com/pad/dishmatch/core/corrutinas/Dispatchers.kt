package com.pad.dishmatch.core.corrutinas

import kotlinx.coroutines.CoroutineDispatcher

/**
 * Hilo donde se hacen las lecturas y escrituras en el almacenamiento.
 *
 * El tema 9 dice que la entrada y salida va en Dispatchers.IO para no bloquear
 * el hilo principal. El problema es que IO no existe en commonMain: lo traen
 * solo las plataformas con hilos de verdad, y esta aplicación también compila
 * para js y wasmJs, donde no hay más que uno.
 *
 * Por eso se declara aquí con expect y cada plataforma dice cuál usa, que es
 * justo para lo que sirve el mecanismo del tema 8. Android y escritorio usan
 * IO; las dos versiones web usan Default, que allí es el único que hay.
 */
expect val dispatcherDeEntradaSalida: CoroutineDispatcher
