package com.mati.db

import org.jetbrains.exposed.dao.id.IntIdTable

object FavoriteTable : IntIdTable("favorites") {
    val userId = reference("users_idusers", UserTable)  // Foreign key to Users table
    val productId = reference("products_idproducts", ProductTable)  // Foreign key to Products table
    // The unique constraint between users and products
//    init {
//        index(true, userId, productId)
//    }
}