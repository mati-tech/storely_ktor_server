package com.mati.plugins.routings

import com.mati.model.Favorite
import com.mati.model.Product
import com.mati.repositories.FavoriteRepository
import com.mati.repositories.OrderItemRepository
import com.mati.repositories.ProductRepository
import com.mati.repositories.impl.FavPostgresRepo
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureFavRouting(repository: FavPostgresRepo) {
    routing {
        route("/fav") {
            // 🔹 Get favorites for a user
            get("/{userId}") {
                val userId = call.parameters["userId"]?.toIntOrNull()
                if (userId == null) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                    return@get
                }
                val favorites = repository.getFavoriteProductsByUser(userId)
                call.respond(favorites)
            }

            // 🔹 Add a favorite
            post {
                val favorite = try {
                    call.receive<Favorite>()
                } catch (e: Exception) {
                    call.respond(HttpStatusCode.BadRequest, "Invalid JSON payload")
                    return@post
                }
                val result = repository.addFavorite(favorite)
                if (result != null) {
                    call.respond(HttpStatusCode.Created, result)
                } else {
                    call.respond(HttpStatusCode.Conflict, "Favorite already exists or invalid user/product ID")
                }
            }
            // 🔹 Remove a favorite (by userId & productId)
            delete {
                val params = call.receive<Favorite>()
                val removed = repository.removeFavorite(params.userId, params.productId)
                if (removed) {
                    call.respond(HttpStatusCode.NoContent)
                } else {
                    call.respond(HttpStatusCode.NotFound, "Favorite not found")
                }
            }
        }
    }
}
