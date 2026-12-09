package com.pad.dishmatch.features.mapa.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PhotonResponse(
    val features: List<PhotonFeature> = emptyList()
)

@Serializable
data class PhotonFeature(
    val properties: PhotonProperties = PhotonProperties(),
    val geometry: PhotonGeometry = PhotonGeometry()
)

@Serializable
data class PhotonProperties(
    @SerialName("osm_id") val osmId: Long = 0L,
    val name: String? = null,
    val street: String? = null,
    val housenumber: String? = null,
    val district: String? = null,
    val locality: String? = null,
    val city: String? = null
)

@Serializable
data class PhotonGeometry(
    val coordinates: List<Double> = emptyList()
)

// Consulta restaurantes reales de Madrid en OpenStreetMap (Photon API) con Ktor
class MapaRemoteDataSource(
    private val httpClient: HttpClient
) {
    suspend fun obtenerRestaurantesMadrid(): List<PhotonFeature> {
        val respuesta: PhotonResponse = httpClient.get(PHOTON_URL) {
            parameter("q", "Madrid")
            parameter("osm_tag", "amenity:restaurant")
            parameter("lat", 40.4168)
            parameter("lon", -3.7038)
            parameter("limit", 30)
        }.body()

        return respuesta.features
    }

    private companion object {
        const val PHOTON_URL = "https://photon.komoot.io/api/"
    }
}
