package com.mati


import com.mati.plugins.configureDatabases
import com.mati.plugins.configureRouting
import com.mati.plugins.routings.*
import com.mati.repositories.impl.*
import com.mati.utils.JwtConfig
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*

fun main(args: Array<String>) {
//    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = 8081, module = Application::module).start(wait = true)
}
fun Application.module() {
    install(ContentNegotiation){
        json()
    }
    val productRepository=  ProductPostgresRepo()
    val userRepository = UserPostgresRepo()
    val favRepository = FavPostgresRepo()
    val basketRepo = BasketPostgresRepo()
    val orderRepo = FullOrderDetailPostgresRepo()

    configureSecurity()
    configureProductRouting(productRepository)
    configureUserRouting(userRepository)
    configureFavRouting(favRepository)
    configureBasketRouting(basketRepo)
    configureFullOrderRouting(orderRepo)
    configureDatabases()
    configureRouting()
}

fun Application.configureSecurity() {
    install(Authentication) {
        jwt("auth-jwt") {
            JwtConfig.configure(this)
        }
    }
}
