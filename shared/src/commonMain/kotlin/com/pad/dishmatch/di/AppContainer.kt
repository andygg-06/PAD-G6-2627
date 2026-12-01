package com.pad.dishmatch.di

import com.pad.dishmatch.features.conocer.data.repository.ConocerRepositoryImpl
import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository
import com.pad.dishmatch.features.conocer.domain.usecase.ObtenerCandidatosUseCase
import com.pad.dishmatch.features.conocer.domain.usecase.ProponerQuedadaUseCase

/**
 * Contenedor de dependencias de la aplicación.
 *
 * Crea una sola vez los repositorios y los casos de uso y se los entrega a quien
 * los necesite, en lugar de que cada pantalla se construya los suyos. Es lo que
 * permite que la capa de presentación no tenga que conocer a la capa de datos:
 * las pantallas y los ViewModel solo reciben casos de uso, que viven en domain.
 */
interface AppContainer {
    val obtenerCandidatosUseCase: ObtenerCandidatosUseCase
    val proponerQuedadaUseCase: ProponerQuedadaUseCase
}

/**
 * Implementación por defecto del contenedor.
 *
 * Los repositorios se declaran privados a propósito: nadie fuera del contenedor
 * puede alcanzarlos. Se crean con `by lazy` para que la instancia se construya
 * la primera vez que de verdad se usa, y para que a partir de ahí sea siempre
 * la misma en toda la aplicación.
 */
class DefaultAppContainer : AppContainer {

    private val conocerRepository: ConocerRepository by lazy {
        ConocerRepositoryImpl()
    }

    override val obtenerCandidatosUseCase: ObtenerCandidatosUseCase by lazy {
        ObtenerCandidatosUseCase(repository = conocerRepository)
    }

    override val proponerQuedadaUseCase: ProponerQuedadaUseCase by lazy {
        ProponerQuedadaUseCase(repository = conocerRepository)
    }
}
