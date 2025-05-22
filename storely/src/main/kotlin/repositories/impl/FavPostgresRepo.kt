package com.mati.repositories.impl

import com.mati.dao.FavoriteDao
import com.mati.dao.ProductDao
import com.mati.dao.UserDao
import com.mati.dao.toProduct
import com.mati.db.FavoriteTable
import com.mati.model.Favorite
import com.mati.model.Product
import com.mati.repositories.FavoriteRepository
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction

//class FavPostgresRepo : FavoriteRepository {
//
//    override suspend fun addFavorite(favorite: Favorite):Favorite {
//        newSuspendedTransaction(Dispatchers.IO) {
//            val favoriteDao = FavoriteDao.new {
//                userId = UserDao[favorite.userId]
//                productId = ProductDao[favorite.productId]
//            }
//            favoriteDao.toFavorite()
//        }
//    }
//
//    override suspend fun removeFavorite(userId: Int, productId: Int): Boolean {
//        return transaction {
//            FavoriteDao.find {
//                (FavoriteTable.userId eq userId) and (FavoriteTable.productId eq productId)
//            }.firstOrNull()?.let {
//                it.delete()
//                true
//            } ?: false
//        }
//    }
//
//
//    override suspend fun getFavoritesByUser(userId: Int): List<Favorite> {
//        return transaction {
//            FavoriteDao.find { FavoriteTable.userId eq userId }
//                .map { it.toFavorite() }
//        }
//    }
//
//
//    private fun FavoriteDao.toFavorite() = Favorite(
//        id = this.id.value,
//        userId= this.userId.id.value,
//        productId = this.productId.id.value
//    )
//}

class FavPostgresRepo : FavoriteRepository {

    override suspend fun addFavorite(favorite: Favorite): Favorite {
        return newSuspendedTransaction(Dispatchers.IO) {
            val favoriteDao = FavoriteDao.new {
                userId = UserDao[favorite.userId]
                productId = ProductDao[favorite.productId]
            }
            favoriteDao.toFavorite()
        }
    }

    override suspend fun removeFavorite(userId: Int, productId: Int): Boolean {
        return newSuspendedTransaction(Dispatchers.IO) {
            FavoriteDao.find {
                (FavoriteTable.userId eq userId) and (FavoriteTable.productId eq productId)
            }.firstOrNull()?.let {
                it.delete()
                true
            } ?: false
        }
    }

//    override suspend fun getFavoritesByUser(userId: Int): List<Favorite> {
//        return newSuspendedTransaction(Dispatchers.IO) {
//            FavoriteDao.find { FavoriteTable.userId eq userId }
//                .map { it.toFavorite() }
//        }
//    }

    override suspend fun getFavoriteProductsByUser(userId: Int): List<Product> {
        return newSuspendedTransaction(Dispatchers.IO) {
            FavoriteDao.find { FavoriteTable.userId eq userId }
                .map { it.productId.toProduct() }
        }
    }

    private fun FavoriteDao.toFavorite() = Favorite(
        id = id.value,
        userId = userId.id.value,
        productId = productId.id.value
    )
}
