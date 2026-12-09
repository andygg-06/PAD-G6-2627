package com.pad.dishmatch.features.restaurantes.domain.model

import dishmatch.shared.generated.resources.Res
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

// Categorías y estilos gastronómicos de un restaurante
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
