package com.mati.plugins

import io.ktor.server.application.*
import java.sql.Connection
import java.sql.DriverManager
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabases() {
    val jdbcUrl = System.getenv("DATABASE_URL")
        ?: error("DATABASE_URL must be set before the server starts")

    Database.connect(
        url = jdbcUrl,
        driver = "org.postgresql.Driver",
    )
}

fun Application.connectToPostgres(embedded: Boolean): Connection {
    Class.forName("org.postgresql.Driver")
    if (embedded) {
        log.info("Using embedded H2 database for testing")
        return DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", "root", "")
    }

    val jdbcUrl = System.getenv("DATABASE_URL")
        ?: error("DATABASE_URL must be set before connecting to PostgreSQL")
    return DriverManager.getConnection(jdbcUrl)
}
