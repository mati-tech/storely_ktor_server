package com.mati.repositories

import com.mati.model.Favorite
import com.mati.model.Product

interface FavoriteRepository {
    suspend fun addFavorite(favorite: Favorite): Favorite
    suspend fun removeFavorite(userId: Int, productId: Int): Boolean
    suspend fun getFavoriteProductsByUser(userId: Int): List<Product>
}

