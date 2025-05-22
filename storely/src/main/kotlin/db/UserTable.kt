package com.mati.db

import org.jetbrains.exposed.dao.id.IntIdTable

object UserTable : IntIdTable("users") {
    val email = varchar("emailusers", 255).uniqueIndex()
    val password = varchar("passwordusers", 255)
    val fullName = varchar("nameusers", 255)
    val role = varchar("role", 50).default("user")
}