package com.mati.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int? = null ,
    val email: String,
    val password: String,
    val full_name: String,
    val role: String = "user",
)
