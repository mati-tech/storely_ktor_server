package com.mati.repositories

import com.mati.model.Basket
import com.mati.model.Product

interface BasketRepository {
    suspend fun addToBasket(userId: Int, productId: Int, quantity: Int): Basket?
    suspend fun getBasketByUserId(userId: Int): List<Product>
    suspend fun getBasketForUser(userId: Int): List<Basket>
    suspend fun updateBasketItem(userId: Int, productId: Int, newQuantity: Int): Boolean
    suspend fun removeFromBasket(userId: Int, productId: Int): Boolean
    suspend fun clearBasket(userId: Int): Boolean
}
