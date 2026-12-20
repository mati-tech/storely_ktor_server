package com.mati.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Int? = null,
    val email: String,
    val password: String,
    val full_name: String,
    val role: String = "user",
)

@Serializable
data class UserPublicResponse(
    val id: Int?,
    val email: String,
    val full_name: String,
    val role: String,
)

fun User.toPublicResponse() = UserPublicResponse(
    id = id,
    email = email,
    full_name = full_name,
    role = role,
)
