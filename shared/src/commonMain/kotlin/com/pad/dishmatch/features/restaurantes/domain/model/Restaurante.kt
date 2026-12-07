package com.pad.dishmatch.features.restaurantes.domain.model

import com.pad.dishmatch.features.restaurantes.domain.model.AdjRestaurante

class Restaurante(
    val nom:String,
    val ubicacion:String,
    val precioMin: Int,
    val precioMax: Int,
    val estilosRestaurante: Array<AdjRestaurante> = emptyArray<AdjRestaurante>(),
    val carta: Array<Plato> = emptyArray<Plato>()





)