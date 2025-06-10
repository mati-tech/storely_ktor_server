package com.mati.repositories.impl


import com.mati.dao.FullOrderDao
import com.mati.dao.ProductDao
import com.mati.dao.UserDao
import com.mati.dao.toProduct
import com.mati.db.FullOrderDetailTable
import com.mati.model.FullOrderDetail
import com.mati.model.FullOrderWithProduct
import com.mati.repositories.FullOrderDetailRepository
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime

class FullOrderDetailPostgresRepo : FullOrderDetailRepository {

    override suspend fun addOrderItem(fullOrderDetail: FullOrderDetail): FullOrderDetail? {
        return newSuspendedTransaction(Dispatchers.IO) {
            val dao = FullOrderDao.new {
                userId = fullOrderDetail.userId
                productId = fullOrderDetail.productId
                price = fullOrderDetail.price
                quantity = fullOrderDetail.quantity
                status = fullOrderDetail.status
                createdAt = fullOrderDetail.createdAt ?: LocalDateTime.now()
            }
            dao.toModel()
        }
    }

//    override suspend fun getOrdersByUserId(userId: Int): List<FullOrderDetail> {
//        return newSuspendedTransaction(Dispatchers.IO) {
//            FullOrderDao.find { FullOrderDetailTable.userId eq userId }
//                .map { it.toModel() }
//        }
//    }
    override suspend fun getOrdersByUserId(userId: Int): List<FullOrderWithProduct> {
        return newSuspendedTransaction(Dispatchers.IO) {
            FullOrderDao.find { FullOrderDetailTable.userId eq userId }
                .map { order ->
                    val product = ProductDao.findById(order.productId)?.toProduct()
                    FullOrderWithProduct(order.toModel(), product!!)
                }
        }
    }


    override suspend fun updateOrderStatus(orderId: Int, newStatus: String): Boolean {
        return newSuspendedTransaction(Dispatchers.IO) {
            FullOrderDao.findById(orderId)?.let {
                it.status = newStatus
                true
            } ?: false
        }
    }

    override suspend fun removeOrderItem(orderId: Int): Boolean {
        return newSuspendedTransaction(Dispatchers.IO) {
            FullOrderDao.findById(orderId)?.let {
                it.delete()
                true
            } ?: false
        }
    }

    override suspend fun clearOrdersByUser(userId: Int): Boolean {
        return newSuspendedTransaction(Dispatchers.IO) {
            FullOrderDao.find { FullOrderDetailTable.userId eq userId }
                .forEach { it.delete() }
            true
        }
    }

//    private fun FullOrderDao.toModel() = FullOrderDetail(
//        id.value,
//        userId,
//        productId,
//        price,
//        quantity,
//        status,
//        createdAt
//    )
    fun FullOrderDao.toModel() = FullOrderDetail(
        id = this.id.value,
        userId = this.userId,
        productId = this.productId,
        price = this.price,
        quantity = this.quantity,
        status = this.status,
        createdAt = this.createdAt
    )

}
