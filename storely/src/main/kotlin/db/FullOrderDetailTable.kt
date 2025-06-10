package com.mati.db

import com.mati.db.BasketTable.references
import org.jetbrains.exposed.dao.id.IntIdTable
import org.jetbrains.exposed.sql.javatime.datetime

object FullOrderDetailTable : IntIdTable("full_order_detail") {
    val userId = integer("user_id").references(UserTable.id) // Foreign key to Users table
    val productId = integer("product_id").references(ProductTable.id)
    val price = decimal("price", 10, 2)
    val quantity = integer("quantity")
    val status = varchar("status", 50).default("Pending")
    val createdAt = datetime("created_at").nullable()
    init {
        uniqueIndex(BasketTable.userId, BasketTable.productId)
    }
}
