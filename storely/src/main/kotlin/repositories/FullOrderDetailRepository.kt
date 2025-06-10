package com.mati.repositories

import com.mati.dao.FullOrderDao
import com.mati.model.FullOrderDetail
import com.mati.model.FullOrderWithProduct
import java.math.BigDecimal

interface FullOrderDetailRepository {
    suspend fun addOrderItem(fullOrderDetail: FullOrderDetail): FullOrderDetail?
    suspend fun getOrdersByUserId(userId: Int): List<FullOrderWithProduct>
    suspend fun updateOrderStatus(orderId: Int, newStatus: String): Boolean
    suspend fun removeOrderItem(orderId: Int): Boolean
    suspend fun clearOrdersByUser(userId: Int): Boolean
}
