package com.pad.dishmatch.features.mapa.data.repository

import com.pad.dishmatch.core.corrutinas.dispatcherDeEntradaSalida
import com.pad.dishmatch.features.mapa.data.remote.MapaRemoteDataSource
import com.pad.dishmatch.features.mapa.data.remote.PhotonFeature
import com.pad.dishmatch.features.mapa.domain.model.PuntoMapa
import com.pad.dishmatch.features.mapa.domain.model.TipoPunto
import com.pad.dishmatch.features.mapa.domain.repository.MapaRepository
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.withContext

// Carga restaurantes reales desde OpenStreetMap (con respaldo local si falla la red) y las citas
class MapaRepositoryImpl(
    private val remoteDataSource: MapaRemoteDataSource? = null
) : MapaRepository {

    private var cacheRestaurantesRemotos: List<PuntoMapa>? = null

    private val citasEjemplo = listOf(
        PuntoMapa(
            id = "4",
            nombre = "Cita con Carlos V.",
            descripcion = "Quedada confirmada para cenar",
            tipo = TipoPunto.CITA,
            direccion = "Puerta del Sol (Kilómetro Cero)",
            distanciaMetros = 450,
            latitud = 40.4168,
            longitud = -3.7038,
            precio = "€€",
            valoracion = 5.0
        ),
        PuntoMapa(
            id = "5",
            nombre = "Cita con Ana R.",
            descripcion = "Quedada confirmada para tomar algo",
            tipo = TipoPunto.CITA,
            direccion = "Plaza del Dos de Mayo",
            distanciaMetros = 1200,
            latitud = 40.4270,
            longitud = -3.7040,
            precio = "€",
            valoracion = 5.0
        )
    )

    private val restaurantesFallback = listOf(
        PuntoMapa(
            id = "1",
            nombre = "El Bistro de Pedro",
            descripcion = "Cocina de mercado en ambiente acogedor",
            tipo = TipoPunto.RESTAURANTE,
            direccion = "Calle del Pez, 14 (Malasaña)",
            distanciaMetros = 350,
            latitud = 40.4235,
            longitud = -3.7058,
            precio = "€€",
            valoracion = 4.7
        ),
        PuntoMapa(
            id = "2",
            nombre = "Taberna La Chulapa",
            descripcion = "Tapas tradicionales y vinos locales",
            tipo = TipoPunto.RESTAURANTE,
            direccion = "Plaza Mayor, 8 (Centro)",
            distanciaMetros = 650,
            latitud = 40.4155,
            longitud = -3.7074,
            precio = "€",
            valoracion = 4.5
        ),
        PuntoMapa(
            id = "3",
            nombre = "Wok & Roll",
            descripcion = "Fusión asiática y platos rápidos",
            tipo = TipoPunto.RESTAURANTE,
            direccion = "Calle Fuencarral, 45 (Chueca)",
            distanciaMetros = 900,
            latitud = 40.4218,
            longitud = -3.7012,
            precio = "€€",
            valoracion = 4.2
        )
    )

    override suspend fun obtenerPuntos(): List<PuntoMapa> = withContext(dispatcherDeEntradaSalida) {
        val restaurantes = cacheRestaurantesRemotos ?: cargarDesdeApi()
        restaurantes + citasEjemplo
    }

    private suspend fun cargarDesdeApi(): List<PuntoMapa> {
        val fuente = remoteDataSource ?: return restaurantesFallback
        val remotos = try {
            fuente.obtenerRestaurantesMadrid()
                .mapNotNull(::aPuntoMapa)
                .filter { it.distanciaMetros <= RADIO_MAX_MADRID_METROS }
                .distinctBy { it.nombre }
                .take(12)
        } catch (_: Exception) {
            emptyList()
        }

        return if (remotos.isNotEmpty()) {
            cacheRestaurantesRemotos = remotos
            remotos
        } else {
            restaurantesFallback
        }
    }

    private fun aPuntoMapa(feature: PhotonFeature): PuntoMapa? {
        val props = feature.properties
        val coords = feature.geometry.coordinates
        if (coords.size < 2) return null

        val nombre = props.name?.takeIf { it.isNotBlank() } ?: return null
        val lon = coords[0]
        val lat = coords[1]

        val barrio = props.locality ?: props.district ?: "Centro"
        val direccion = when {
            props.street != null && props.housenumber != null ->
                "${props.street}, ${props.housenumber} ($barrio)"
            props.street != null -> "${props.street} ($barrio)"
            else -> "$barrio, Madrid"
        }

        return PuntoMapa(
            id = "osm_${props.osmId}_${nombre.hashCode()}",
            nombre = nombre,
            descripcion = "Restaurante en $barrio (OpenStreetMap)",
            tipo = TipoPunto.RESTAURANTE,
            direccion = direccion,
            distanciaMetros = calcularDistanciaMetros(CENTRO_LAT, CENTRO_LON, lat, lon),
            latitud = lat,
            longitud = lon
        )
    }

    // Distancia en metros (fórmula de Haversine)
    private fun calcularDistanciaMetros(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Int {
        val radioTierraMetros = 6_371_000.0
        val dLat = (lat2 - lat1) * PI / 180.0
        val dLon = (lon2 - lon1) * PI / 180.0
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (radioTierraMetros * c).roundToInt()
    }

    private companion object {
        const val CENTRO_LAT = 40.4168
        const val CENTRO_LON = -3.7038
        const val RADIO_MAX_MADRID_METROS = 2500
    }
}
