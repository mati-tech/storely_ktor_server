package com.mati.plugins.routings

import com.mati.model.ApiResponse
import com.mati.model.User
import com.mati.model.toPublicResponse
import com.mati.repositories.UserRepository
import com.mati.utils.JwtConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import model.UserLoginRequest
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

fun Application.configureUserRouting(repository: UserRepository) {
    val passwordEncoder = BCryptPasswordEncoder()

    routing {
        post("/register") {
            val user = try {
                call.receive<User>()
            } catch (_: Exception) {
                call.respond(HttpStatusCode.BadRequest, ApiResponse("Invalid registration data"))
                return@post
            }

            if (user.email.isBlank() || user.password.length < 8 || user.full_name.isBlank()) {
                call.respond(HttpStatusCode.BadRequest, ApiResponse("Email, name and a password of at least 8 characters are required"))
                return@post
            }

            if (repository.userExistsByEmail(user.email)) {
                call.respond(HttpStatusCode.Conflict, ApiResponse("User already exists"))
                return@post
            }

            val newUser = user.copy(
                id = null,
                password = passwordEncoder.encode(user.password),
                role = "user",
            )
            repository.createUser(newUser)
            call.respond(HttpStatusCode.Created, ApiResponse("Registered successfully"))
        }

        post("/login") {
            val request = try {
                call.receive<UserLoginRequest>()
            } catch (_: Exception) {
                call.respond(HttpStatusCode.BadRequest, "Invalid login request")
                return@post
            }

            val user = repository.getUserByEmail(request.email)
            if (user == null) {
                call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
                return@post
            }

            // Existing records may contain a legacy plaintext password because
            // older versions stored it directly. Upgrade it after one successful
            // login; all newly registered/updated passwords are BCrypt hashes.
            val isBcryptHash = user.password.startsWith("$2a$") ||
                user.password.startsWith("$2b$") ||
                user.password.startsWith("$2y$")
            val passwordIsValid = if (isBcryptHash) {
                passwordEncoder.matches(request.password, user.password)
            } else {
                request.password == user.password
            }

            if (!passwordIsValid) {
                call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
                return@post
            }

            if (!isBcryptHash) {
                val userId = user.id
                if (userId == null) {
                    call.respond(HttpStatusCode.InternalServerError, "Unable to upgrade account credentials")
                    return@post
                }
                repository.updateUser(
                    userId,
                    user.copy(password = passwordEncoder.encode(request.password)),
                )
            }

            val token = JwtConfig.generateToken(user.email, user.role)
            call.respond(mapOf("token" to token))
        }

        authenticate("auth-jwt") {
            route("/users") {
                get {
                    if (!call.requireAdmin()) return@get
                    val users = repository.getAllUsers().map { it.toPublicResponse() }
                    call.respond(users)
                }

                get("/byId/{userId}") {
                    if (!call.requireAdmin()) return@get
                    val userId = call.parameters["userId"]?.toIntOrNull()
                    if (userId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                        return@get
                    }
                    val user = repository.getUserById(userId)
                    if (user == null) {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                        return@get
                    }
                    call.respond(user.toPublicResponse())
                }

                get("/byEmail/{email}") {
                    if (!call.requireAdmin()) return@get
                    val email = call.parameters["email"]
                    if (email.isNullOrBlank()) {
                        call.respond(HttpStatusCode.BadRequest, "Email is required")
                        return@get
                    }
                    val user = repository.getUserByEmail(email)
                    if (user == null) {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                        return@get
                    }
                    call.respond(user.toPublicResponse())
                }

                put("/{userId}") {
                    if (!call.requireAdmin()) return@put
                    val userId = call.parameters["userId"]?.toIntOrNull()
                    if (userId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                        return@put
                    }
                    val update = try {
                        call.receive<User>()
                    } catch (_: Exception) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid user data")
                        return@put
                    }
                    val updated = repository.updateUser(
                        userId,
                        update.copy(password = passwordEncoder.encode(update.password)),
                    )
                    if (updated) {
                        call.respond(HttpStatusCode.OK, "User updated successfully")
                    } else {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                    }
                }

                delete("/{userId}") {
                    if (!call.requireAdmin()) return@delete
                    val userId = call.parameters["userId"]?.toIntOrNull()
                    if (userId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                        return@delete
                    }
                    val deleted = repository.deleteUser(userId)
                    if (deleted) {
                        call.respond(HttpStatusCode.NoContent)
                    } else {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                    }
                }
            }
        }
    }
}

private suspend fun ApplicationCall.requireAdmin(): Boolean {
    val role = principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()
    if (role != "admin") {
        respond(HttpStatusCode.Forbidden, "Admin access required")
        return false
    }
    return true
}
