package com.example.noticiasuteqjm.models

import kotlinx.serialization.Serializable

@Serializable
data class VideoYoutube(
    val id: Long,
    val titulo: String? = null,
    val fecha_publicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null
)
