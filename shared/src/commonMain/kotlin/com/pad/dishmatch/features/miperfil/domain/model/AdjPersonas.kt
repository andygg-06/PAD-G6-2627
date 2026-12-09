package com.pad.dishmatch.features.miperfil.domain.model

import dishmatch.shared.generated.resources.Res
import dishmatch.shared.generated.resources.adj_persona_alto
import dishmatch.shared.generated.resources.adj_persona_bajo
import dishmatch.shared.generated.resources.adj_persona_deportista
import dishmatch.shared.generated.resources.adj_persona_fiestero
import dishmatch.shared.generated.resources.adj_persona_romantico

import org.jetbrains.compose.resources.StringResource

// Rasgos de personalidad para describir el perfil y buscar compatibilidad
enum class AdjPersonas(val adj: StringResource){
    FIESTERO(Res.string.adj_persona_fiestero),
    ALTO(Res.string.adj_persona_alto),
    BAJO(Res.string.adj_persona_bajo),
    ROMANTICO(Res.string.adj_persona_romantico),
    DEPORTISTA(Res.string.adj_persona_deportista),
}
