package com.mati.dao

import com.mati.db.FavoriteTable
import com.mati.db.UserTable
import com.mati.model.Favorite
import org.jetbrains.exposed.dao.IntEntity
import org.jetbrains.exposed.dao.IntEntityClass
import org.jetbrains.exposed.dao.id.EntityID

class FavoriteDao(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<FavoriteDao>(FavoriteTable)
    var userId by UserDao referencedOn FavoriteTable.userId
    var productId by ProductDao referencedOn FavoriteTable.productId
}