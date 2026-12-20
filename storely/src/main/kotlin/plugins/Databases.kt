package com.mati.plugins

import io.ktor.server.application.*
import java.sql.Connection
import java.sql.DriverManager
import org.jetbrains.exposed.sql.Database

private fun setting(name: String): String? =
    System.getenv(name) ?: System.getProperty(name)

fun Application.configureDatabases() {
    val jdbcUrl = setting("DATABASE_URL")
        ?: error("DATABASE_URL must be set before the server starts")
    val driver = setting("DATABASE_DRIVER") ?: "org.postgresql.Driver"

    Database.connect(
        url = jdbcUrl,
        driver = driver,
    )
}

fun Application.connectToPostgres(embedded: Boolean): Connection {
    if (embedded) {
        Class.forName("org.h2.Driver")
        log.info("Using embedded H2 database for testing")
        return DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", "sa", "")
    }

    val driver = setting("DATABASE_DRIVER") ?: "org.postgresql.Driver"
    Class.forName(driver)
    val jdbcUrl = setting("DATABASE_URL")
        ?: error("DATABASE_URL must be set before connecting to PostgreSQL")
    return DriverManager.getConnection(jdbcUrl)
}
