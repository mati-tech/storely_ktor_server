package com.mati.dao

import com.mati.db.FavoriteTable
import com.mati.db.FullOrderDetailTable
import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID

class FullOrderDao(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<FullOrderDao>(FullOrderDetailTable)

    var userId by FullOrderDetailTable.userId
    var productId by FullOrderDetailTable.productId
    var price by FullOrderDetailTable.price
    var quantity by FullOrderDetailTable.quantity
    var status by FullOrderDetailTable.status
    var createdAt by FullOrderDetailTable.createdAt

    val user by UserDao referencedOn FullOrderDetailTable.userId
    val product by ProductDao referencedOn FullOrderDetailTable.productId
}
