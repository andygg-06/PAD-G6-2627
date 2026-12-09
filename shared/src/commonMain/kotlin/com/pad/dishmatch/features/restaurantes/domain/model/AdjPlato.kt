package com.pad.dishmatch.features.restaurantes.domain.model

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.adj_plato_alergia_frutos_secos
import dishmatch.shared.generated.resources.adj_plato_alergia_pescado
import dishmatch.shared.generated.resources.adj_plato_celiaco
import dishmatch.shared.generated.resources.adj_plato_intolerante_lactosa
import dishmatch.shared.generated.resources.adj_plato_proteina
import dishmatch.shared.generated.resources.adj_plato_saludable
import dishmatch.shared.generated.resources.adj_plato_vegano
import dishmatch.shared.generated.resources.adj_plato_vegetariano
import org.jetbrains.compose.resources.StringResource

// Etiquetas de dietas, alergias e intolerancias aplicables a un plato o perfil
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
