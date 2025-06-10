package com.mati.model

import kotlinx.serialization.Serializable


@Serializable
data class FullOrderWithProduct(
    val orderDetail: FullOrderDetail,
    val product: Product
)
