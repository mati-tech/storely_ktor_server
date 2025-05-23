package model

import kotlinx.serialization.Serializable


@Serializable
data class BasketDeleteRequest(
    val userId: Int, val productId: Int
)
