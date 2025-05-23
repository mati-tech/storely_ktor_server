package com.mati.model

import com.mati.utils.LocalDateTimeSerializer
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.time.LocalDateTime


@Serializable
data class Basket(
    val id: Int? = null,
    val userId: Int,
    val productId: Int,
    val quantity: Int,
    @Serializable(with = LocalDateTimeSerializer::class)
    val addedAt: LocalDateTime? = null
)
