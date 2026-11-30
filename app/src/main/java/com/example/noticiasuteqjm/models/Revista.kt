package com.example.noticiasuteqjm.models

import kotlinx.serialization.Serializable

@Serializable
data class Revista(
    val id: Long,
    val titulo: String? = null,
    val anio: Int? = null,
    val mes: Int? = null,
    val url: String? = null,
    val imagen: String? = null
)
