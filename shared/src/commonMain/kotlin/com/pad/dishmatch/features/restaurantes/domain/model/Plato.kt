package com.pad.dishmatch.features.restaurantes.domain.model

import com.pad.dishmatch.features.restaurantes.domain.model.AdjPlato

// Plato de la carta de un restaurante con su precio y etiquetas de dieta
class Plato(
    val nom:String,
    val precio: Int,

    val tipo: Array<AdjPlato> = emptyArray<AdjPlato>()



)
