package com.mati.plugins.routings

import com.mati.model.Product
import com.mati.repositories.BasketRepository

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.routing.*
import io.ktor.server.response.*

import com.mati.model.Basket
import com.mati.repositories.impl.BasketPostgresRepo
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import model.BasketDeleteRequest

fun Application.configureBasketRouting(repository: BasketPostgresRepo) {
    routing {
        route("/basket") {
            // 🔹 Get basket items for a user
            get("/products/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@get
                }
                val items = repository.getBasketByUserId(userId)
                call.respond(items)
            }
            get("/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@get
                }
                val items = repository.getBasketForUser(userId)
                call.respond(items)
            }

            // 🔹 Add item to basket
            post("/add") {
                val basket = try {
                    call.receive<Basket>()
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid JSON payload")
                    return@post
                }
                val addedItem = repository.addToBasket(basket.userId, basket.productId, basket.quantity)
                if (addedItem != null) {
                    call.respond(HttpStatusCode.Created, addedItem)
                } else {
                    call.respond(HttpStatusCode.InternalServerError, "Could not add item to basket")
                }
            }

            // 🔹 Update quantity of a basket item
            put("/update") {
                val basket = try {
                    call.receive<Basket>()
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid JSON payload")
                    return@put
                }
                val updated = repository.updateBasketItem(basket.userId, basket.productId, basket.quantity)
                if (updated) {
                    call.respond(HttpStatusCode.OK, "Quantity updated")
                } else {
                    call.respond(HttpStatusCode.NotFound, "Basket item not found")
                }
            }

            // 🔹 Remove item from basket
            delete("/remove") {
                val basket = try {
                    call.receive<BasketDeleteRequest>()
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid JSON payload")
                    return@delete
                }
                val removed = repository.removeFromBasket(basket.userId, basket.productId)
                if (removed) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Basket item not found")
                }
            }

            // 🔹 Clear entire basket
            delete("/clear/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@delete
                }
                repository.clearBasket(userId)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
