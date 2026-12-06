package com.pad.dishmatch.features.calendario.domain.model

/**
 * Una cita del calendario.
 *
 * `mes` y `anio` no estaban antes: con el calendario clavado en noviembre
 * bastaba el día, pero ahora que sigue la fecha real hacen falta para no
 * enseñar la misma cita en todos los meses del año.
 */
data class Cita(
    val id: String,
    val personaNombre: String,
    val restauranteNombre: String,
    val ubicacion: String,
//    val fecha: String,
    val hora: String,
    val diaMes: Int,
    val mes: Int,
    val anio: Int,
    val estado: String = "Confirmada"
)