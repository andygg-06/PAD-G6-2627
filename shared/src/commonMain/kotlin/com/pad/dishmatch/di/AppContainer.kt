package com.pad.dishmatch.di

import com.pad.dishmatch.features.conocer.data.repository.ConocerRepositoryImpl
import com.pad.dishmatch.features.conocer.domain.repository.ConocerRepository
import com.pad.dishmatch.features.conocer.domain.usecase.ObtenerCandidatosUseCase
import com.pad.dishmatch.features.conocer.domain.usecase.ProponerQuedadaUseCase
import com.pad.dishmatch.features.calendario.data.repository.CalendarioRepositoryImpl
import com.pad.dishmatch.features.calendario.domain.repository.CalendarioRepository
import com.pad.dishmatch.features.calendario.domain.usecase.CalcularAvisoDeCitaUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.CancelarCitaUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.GuardarPlanUseCase
import com.pad.dishmatch.features.calendario.domain.usecase.ObtenerCitasUseCase
import com.pad.dishmatch.features.restaurantes.data.repository.RestauranteRepositoryImpl
import com.pad.dishmatch.features.restaurantes.domain.repository.RestauranteRepository
import com.pad.dishmatch.features.restaurantes.domain.usecase.AgregarRestauranteUseCase
import com.pad.dishmatch.features.restaurantes.domain.usecase.ObtenerRestaurantesUseCase
import com.pad.dishmatch.features.restaurantes.domain.usecase.RecomendarPlatoUseCase

/**
 * Contenedor de dependencias de la aplicación.
 *
 * Crea una sola vez los repositorios y los casos de uso y se los entrega a quien
 * los necesite, en lugar de que cada pantalla se construya los suyos. Es lo que
 * permite que la capa de presentación no tenga que conocer a la capa de datos:
 * las pantallas y los ViewModel solo reciben casos de uso, que viven en domain.
 */
interface AppContainer {
    // conocer
    val obtenerCandidatosUseCase: ObtenerCandidatosUseCase
    val proponerQuedadaUseCase: ProponerQuedadaUseCase

    // restaurantes
    val obtenerRestaurantesUseCase: ObtenerRestaurantesUseCase
    val agregarRestauranteUseCase: AgregarRestauranteUseCase
    val recomendarPlatoUseCase: RecomendarPlatoUseCase

    // calendario
    val obtenerCitasUseCase: ObtenerCitasUseCase
    val guardarPlanUseCase: GuardarPlanUseCase
    val cancelarCitaUseCase: CancelarCitaUseCase
    val calcularAvisoDeCitaUseCase: CalcularAvisoDeCitaUseCase
}

/**
 * Implementación por defecto del contenedor.
 *
 * Los repositorios se declaran privados a propósito: nadie fuera del contenedor
 * puede alcanzarlos. Se crean con `by lazy` para que la instancia se construya
 * la primera vez que de verdad se usa, y para que a partir de ahí sea siempre
 * la misma en toda la aplicación. Eso importa con los locales: los que crea el
 * usuario viven en el repositorio, y con dos instancias distintas se perderían.
 */
class DefaultAppContainer : AppContainer {

    private val conocerRepository: ConocerRepository by lazy {
        ConocerRepositoryImpl()
    }

    private val restauranteRepository: RestauranteRepository by lazy {
        RestauranteRepositoryImpl()
    }

    private val calendarioRepository: CalendarioRepository by lazy {
        CalendarioRepositoryImpl()
    }

    override val obtenerCandidatosUseCase: ObtenerCandidatosUseCase by lazy {
        ObtenerCandidatosUseCase(repository = conocerRepository)
    }

    override val proponerQuedadaUseCase: ProponerQuedadaUseCase by lazy {
        ProponerQuedadaUseCase(repository = conocerRepository)
    }

    override val obtenerRestaurantesUseCase: ObtenerRestaurantesUseCase by lazy {
        ObtenerRestaurantesUseCase(repository = restauranteRepository)
    }

    override val agregarRestauranteUseCase: AgregarRestauranteUseCase by lazy {
        AgregarRestauranteUseCase(repository = restauranteRepository)
    }

    // No necesita repositorio: trabaja sobre la carta del local ya elegido
    override val recomendarPlatoUseCase: RecomendarPlatoUseCase by lazy {
        RecomendarPlatoUseCase()
    }

    override val obtenerCitasUseCase: ObtenerCitasUseCase by lazy {
        ObtenerCitasUseCase(repository = calendarioRepository)
    }

    override val guardarPlanUseCase: GuardarPlanUseCase by lazy {
        GuardarPlanUseCase(repository = calendarioRepository)
    }

    override val cancelarCitaUseCase: CancelarCitaUseCase by lazy {
        CancelarCitaUseCase(repository = calendarioRepository)
    }

    // Tampoco necesita repositorio: solo hace cuentas con el reloj
    override val calcularAvisoDeCitaUseCase: CalcularAvisoDeCitaUseCase by lazy {
        CalcularAvisoDeCitaUseCase()
    }
}
