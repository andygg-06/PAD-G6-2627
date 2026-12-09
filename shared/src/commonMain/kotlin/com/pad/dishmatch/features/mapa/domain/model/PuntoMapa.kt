package com.pad.dishmatch.features.mapa.domain.model

// Distingue si el marcador del mapa es un restaurante o una cita confirmada
enum class TipoPunto {
    RESTAURANTE,
    CITA
}

// Representa un punto geográfico que se dibuja en el mapa
data class PuntoMapa(
    val id: String,
    val nombre: String,
    val descripcion: String,
    val tipo: TipoPunto,
    val direccion: String,
    val distanciaMetros: Int,
    val latitud: Double,
    val longitud: Double,
    val precio: String = "€€",
    val valoracion: Double = 4.5
)
