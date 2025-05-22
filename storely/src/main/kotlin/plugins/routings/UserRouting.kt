package com.mati.plugins.routings

import com.mati.dao.UserDao
import com.mati.model.ApiResponse
import com.mati.model.User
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

//    routing {
//        route("/users") {
//            // Get all users
//            get {
//                val users = repository.getAllUsers()
//                call.respond(users)
//            }
//            // Get user by ID
//            get("/{userId}") {
//                val userId = call.parameters["userId"]?.toIntOrNull()
//                if (userId == null) {
//                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
//                    return@get
//                }
//                val user = repository.getUserById(userId)
//                if (user == null) {
//                    call.respond(HttpStatusCode.NotFound, "User not found")
//                } else {
//                    call.respond(user)
//                }
//            }
//
//            // Get user by email
//            get("/email") {
//                val email = call.request.queryParameters["email"]
//                if (email.isNullOrBlank()) {
//                    call.respond(HttpStatusCode.BadRequest, "Email query parameter is required")
//                    return@get
//                }
//                val user = repository.getUserByEmail(email)
//                if (user == null) {
//                    call.respond(HttpStatusCode.NotFound, "User not found")
//                } else {
//                    call.respond(user)
//                }
//            }
//
//            // Create user
//            post {
//                try {
//                    val user = call.receive<User>()
//                    repository.createUser(user)
//                    call.respond(HttpStatusCode.Created)
//                } catch (e: Exception) {
//                    call.respond(HttpStatusCode.BadRequest, "Invalid user data")
//                }
//            }
//
//            // Update user
//            put("/{userId}") {
//                val userId = call.parameters["userId"]?.toIntOrNull()
//                if (userId == null) {
//                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
//                    return@put
//                }
//
//                // Fetch the existing user before updating
//                val existingUser = repository.getUserById(userId)
//                if (existingUser == null) {
//                    call.respond(HttpStatusCode.NotFound, "User not found")
//                    return@put
//                }
//
//                try {
//                    // Receive the updated user data
//                    val user = call.receive<User>()
//
//                    // Update the user using the repository method
//                    val updatedUser = repository.updateUser(userId, user)
//
//                    // Respond based on the result
//                    if (updatedUser == null) {
//                        call.respond(HttpStatusCode.NotFound, "User not found")
//                    } else {
//                        call.respond(HttpStatusCode.OK, updatedUser)  // Respond with the updated user model
//                    }
//                } catch (e: Exception) {
//                    call.respond(HttpStatusCode.BadRequest, "Invalid user data: ${e.message}")
//                }
//            }
//
//            // Delete user
//            delete("/{userId}") {
//                val userId = call.parameters["userId"]?.toIntOrNull()
//                if (userId == null) {
//                    call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
//                    return@delete
//                }
//                if (repository.deleteUser(userId)) {
//                    call.respond(HttpStatusCode.NoContent)
//                } else {
//                    call.respond(HttpStatusCode.NotFound, "User not found")
//                }
//            }
//        }
//    }


    // from the dca one

    routing {
        val passwordEncoder = BCryptPasswordEncoder()
        // Login route outside the /users block
//        post("/register") {
//            try {
//                val user = call.receive<User>()
//
//                // Check if user already exists by email
//                if (repository.userExistsByEmail(user.email)) {
//                    call.respond(HttpStatusCode.Conflict, ApiResponse("User already exists"))
//                    return@post
//                }
//
//                // Hash the password
//                val hashedPassword = passwordEncoder.encode(user.password)
//                // Create a new user object with the hashed password
//                val newUser = user.copy(password = hashedPassword, role = "user") // Set role to "user"
//
//                repository.createUser(newUser)
//                call.respond(HttpStatusCode.Created, ApiResponse("Registered successfully"))
//            } catch (e: Exception) {
//                println("Registration error: ${e.message}")
//                call.respond(HttpStatusCode.BadRequest, ApiResponse("Invalid registration data"))
//            }
//        }
        post("/register") {
            println("Received POST /register request")

            try {
                // Step 1: Receive user
                val user = call.receive<User>()
                println("Received user data: $user")

                // Step 2: Check if user already exists
                val userExists = repository.userExistsByEmail(user.email)
                println("User exists by email: $userExists")

                if (userExists) {
                    println("User already exists, sending 409 Conflict")
                    call.respond(HttpStatusCode.Conflict, ApiResponse("User already exists"))
                    return@post
                }

                // Step 3: Hash password
//                val hashedPassword = passwordEncoder.encode(user.password)
                println("Password hashed successfully")

                // Step 4: Create new user object
//                val newUser = user.copy(password = hashedPassword, role = "user")
//                println("New user object created: $newUser")

                // Step 5: Store new user in repository
                repository.createUser(user)
                println("New user stored in database")

                // Step 6: Respond with success
                call.respond(HttpStatusCode.Created, ApiResponse("Registered successfully"))
                println("Responded with 201 Created")

            } catch (e: Exception) {
                println("Registration error: ${e.message}")
                call.respond(HttpStatusCode.BadRequest, ApiResponse("Invalid registration data"))
            }
        }


        // Login route
        post("/login") {
            try {
                val request = call.receive<UserLoginRequest>()
                val user = repository.getUserByEmail(request.email)

                if (user != null) {
                    // Verify the entered password against the stored hashed password
//                    val isPasswordValid = passwordEncoder.matches(request.password, user.password)
                    val token = JwtConfig.generateToken(user.email, user.role)
                    call.respond(mapOf("token" to token))
//                    if (isPasswordValid) {
//                        val token = JwtConfig.generateToken(user.email, user.role)
//                        call.respond(mapOf("token" to token))
//                    } else {
//                        call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
//                    }
                } else {
                    call.respond(HttpStatusCode.Unauthorized, "Invalid credentials")
                }
            } catch (e: Exception) {
                println("Login error: ${e.message}")
                call.respond(HttpStatusCode.BadRequest, "Invalid login request")
            }
        }

//        authenticate("auth-jwt") {
            route("/users") {
                // Get all users
                get {
                    val principal = call.principal<JWTPrincipal>()
                    val role = principal!!.payload.getClaim("role").asString()

                    if (role != "admin") {
                        call.respond(HttpStatusCode.Forbidden, "Only admin can access this.")
                        return@get
                    }

                    val users = repository.getAllUsers()
                    call.respond(users)
                }

                // Get user by ID
                get("/byId/{userId}") {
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
                    call.respond(user)
                }

                // Get user by email
                get("/byEmail/{email}") {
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
                    call.respond(user)
                }

                //             Create a new user
//                post {
//                    try {
//                        val user = call.receive<User>()
//                        // Check if email already exists
//                        if (repository.userExistsByEmail(user.email)) {
//                            call.respond(HttpStatusCode.Conflict, "User with this email already exists")
//                            return@post
//                        }
//                        repository.createUser(user)
//                        call.respond(HttpStatusCode.Created, user)
//                    } catch (e: Exception) {
//                        println("Error: ${e.message}")
//                        call.respond(HttpStatusCode.BadRequest, "Invalid user data")
//                    }
//                }

                //            post {
                //                try {
                //                    val user = call.receive<User>()
                //                    repository.createUser(user)
                //                    call.respond(HttpStatusCode.Created)
                //                } catch (e: Exception) {
                //                    call.respond(HttpStatusCode.BadRequest, "Invalid user data")
                //                }
                //            }

                // Update an existing user
                put("/{userId}") {
                    val userId = call.parameters["userId"]?.toIntOrNull()
                    if (userId == null) {
                        call.respond(HttpStatusCode.BadRequest, "Invalid user ID")
                        return@put
                    }
                    val user = call.receive<User>()
                    val updated = repository.updateUser(userId, user)
                    if (updated) {
                        call.respond(HttpStatusCode.OK, "User updated successfully")
                    } else {
                        call.respond(HttpStatusCode.NotFound, "User not found")
                    }
                }

                // Delete a user by ID
                delete("/{userId}") {
                    val principal = call.principal<JWTPrincipal>()
                    val role = principal!!.payload.getClaim("role").asString()

                    if (role != "admin") {
                        call.respond(HttpStatusCode.Forbidden, "Only admin can delete users.")
                        return@delete
                    }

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
//            }
        }
    }
}