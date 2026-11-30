package com.example.noticiasuteqjm.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
@Serializable
data class Noticia(
    val id: Long,
    val titulo: String? = null,
    val categoria: String? = null,
    val fecha_publicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null,
    val datos_api: JsonObject? = null
)
