package com.pad.dishmatch.model

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.adj_persona_alto
import dishmatch.shared.generated.resources.adj_persona_bajo
import dishmatch.shared.generated.resources.adj_persona_deportista
import dishmatch.shared.generated.resources.adj_persona_fiestero
import dishmatch.shared.generated.resources.adj_persona_romantico
import dishmatch.shared.generated.resources.adj_plato_alergia_frutos_secos
import dishmatch.shared.generated.resources.adj_plato_alergia_pescado
import dishmatch.shared.generated.resources.adj_plato_celiaco
import dishmatch.shared.generated.resources.adj_plato_intolerante_lactosa
import dishmatch.shared.generated.resources.adj_plato_proteina
import dishmatch.shared.generated.resources.adj_plato_saludable
import dishmatch.shared.generated.resources.adj_plato_vegano
import dishmatch.shared.generated.resources.adj_plato_vegetariano
import dishmatch.shared.generated.resources.adj_restaurante_asiatico
import dishmatch.shared.generated.resources.adj_restaurante_bar
import dishmatch.shared.generated.resources.adj_restaurante_cafe
import dishmatch.shared.generated.resources.adj_restaurante_elegante
import dishmatch.shared.generated.resources.adj_restaurante_indio
import dishmatch.shared.generated.resources.adj_restaurante_italiano
import dishmatch.shared.generated.resources.adj_restaurante_restaurante
import dishmatch.shared.generated.resources.adj_restaurante_theme_park
import dishmatch.shared.generated.resources.adj_restaurante_tradicional
import dishmatch.shared.generated.resources.adj_restaurante_urbano

import org.jetbrains.compose.resources.StringResource

enum class AdjPersonas(val adj: StringResource){
    FIESTERO(Res.string.adj_persona_fiestero),
    ALTO(Res.string.adj_persona_alto),
    BAJO(Res.string.adj_persona_bajo),
    ROMANTICO(Res.string.adj_persona_romantico),
    DEPORTISTA(Res.string.adj_persona_deportista),
}

enum class AdjRestaurante(val adj: StringResource) {
    ELEGANTE(Res.string.adj_restaurante_elegante),
    URBANO(Res.string.adj_restaurante_urbano),
    TRADICIONAL(Res.string.adj_restaurante_tradicional),
    RESTAURANTE(Res.string.adj_restaurante_restaurante),
    BAR(Res.string.adj_restaurante_bar),
    CAFE(Res.string.adj_restaurante_cafe),
    THEME_PARK(Res.string.adj_restaurante_theme_park),
    ITALIANO(Res.string.adj_restaurante_italiano),
    INDIO(Res.string.adj_restaurante_indio),
    ASIATICO(Res.string.adj_restaurante_asiatico),
}

enum class AdjPlato(val adj: StringResource) {
    ALERGIA_PESCADO(Res.string.adj_plato_alergia_pescado),
    ALERGIA_FRUTOS_SECOS(Res.string.adj_plato_alergia_frutos_secos),
    INTOLERANTE_LACTOSA(Res.string.adj_plato_intolerante_lactosa),
    PROTEINA(Res.string.adj_plato_proteina),
    VEGANO(Res.string.adj_plato_vegano),
    VEGETARIANO(Res.string.adj_plato_vegetariano),
    SALUDABLE(Res.string.adj_plato_saludable),
    CELIACO(Res.string.adj_plato_celiaco),
}