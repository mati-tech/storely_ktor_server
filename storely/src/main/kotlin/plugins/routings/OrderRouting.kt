package com.mati.plugins.routings

import com.mati.repositories.CategoryRepository
import com.mati.repositories.OrderRepository
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*

import com.mati.model.FullOrderDetail
import com.mati.repositories.impl.FullOrderDetailPostgresRepo
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*



fun Application.configureFullOrderRouting(repository: FullOrderDetailPostgresRepo) {
    routing {
        route("/orders") {
            // 🔹 Get all orders for a user
            get("/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@get
                }
                val orders = repository.getOrdersByUserId(userId)
                call.respond(orders)
            }

            // 🔹 Add a new order item
            post("/add") {
                val order = try {
                    call.receive<FullOrderDetail>()
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid JSON payload")
                    return@post
                }

                val addedOrder = repository.addOrderItem(order)
                if (addedOrder != null) {
                    call.respond(HttpStatusCode.Created, addedOrder)
                } else {
                    call.respond(HttpStatusCode.InternalServerError, "Could not add order item")
                }
            }

            // 🔹 Update the status of an order item
            put("/update/{orderId}") {
                val orderId = call.parameters["orderId"]?.toIntOrNull()
                val status = call.request.queryParameters["status"]
                if (orderId == null || status.isNullOrBlank()) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid order ID or status")
                    return@put
                }

                val updated = repository.updateOrderStatus(orderId, status)
                if (updated) {
                    call.respond(HttpStatusCode.OK, "Order status updated")
                } else {
                    call.respond(HttpStatusCode.NotFound, "Order item not found")
                }
            }

            // 🔹 Remove an order item
            delete("/remove/{orderId}") {
                val orderId = call.parameters["orderId"]?.toIntOrNull()
                if (orderId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid order ID")
                    return@delete
                }

                val removed = repository.removeOrderItem(orderId)
                if (removed) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Order item not found")
                }
            }

            // 🔹 Clear all orders for a user
            delete("/clear/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@delete
                }

                repository.clearOrdersByUser(userId)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
