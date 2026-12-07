package com.pad.dishmatch

import kotlinx.serialization.Serializable

//cada pantalla de la app estan aqui
//una ruta dice a donde ir y que datos lleva, sin ui
@Serializable
sealed interface Route {

    //pantallas sin datos: data object
    @Serializable data object Login : Route
    @Serializable data object Registro : Route
    @Serializable data object Principal : Route
    @Serializable data object Calendario : Route
    @Serializable data object Mapa : Route
    @Serializable data object Ajustes : Route
    @Serializable data object Perfil : Route
    @Serializable data object Conocer : Route
    @Serializable data object Restaurantes : Route
    @Serializable data object CrearRestaurante : Route
    @Serializable data object Recomendacion : Route
}