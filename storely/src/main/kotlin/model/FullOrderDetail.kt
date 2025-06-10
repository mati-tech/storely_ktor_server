package com.mati.model

import com.mati.utils.BigDecimalSerializer
import com.mati.utils.LocalDateTimeSerializer
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

@Serializable
data class FullOrderDetail(
    val id: Int? = null,
    val userId: Int,
    val productId: Int,
    @Serializable(with = BigDecimalSerializer::class)
    val price: BigDecimal,
    val quantity: Int,
    val status: String = "Pending",
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime? = null
)