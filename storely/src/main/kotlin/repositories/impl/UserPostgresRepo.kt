package com.mati.repositories.impl

import com.mati.dao.UserDao
import com.mati.db.UserTable
import com.mati.model.User
import com.mati.repositories.UserRepository
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

class UserPostgresRepo : UserRepository {

    override suspend fun createUser(user: User): User {
        return transaction {
            UserDao.new {
                email = user.email
                password = user.password
                fullName = user.full_name
                role = "user"
            }.toUser()
        }
    }

    override suspend fun getUserById(id: Int): User? {
        return transaction {
            UserDao.findById(id)?.toUser()
        }
    }

    override suspend fun getUserByEmail(email: String): User? {
        return transaction {
            UserDao.find { UserTable.email eq email }.singleOrNull()?.toUser()
        }
    }

    override suspend fun getAllUsers(): List<User> {
        return transaction {
            UserDao.all().map { it.toUser() }
        }
    }

    override suspend fun updateUser(id: Int, user: User): Boolean {
        return transaction {
            val existingUser = UserDao.findById(id) ?: return@transaction false
            existingUser.apply {
                email = user.email
                password = user.password
                fullName = user.full_name
            }
            true
        }
    }

    override suspend fun deleteUser(id: Int): Boolean {
        return transaction {
            val user = UserDao.findById(id) ?: return@transaction false
            user.delete()
            true
        }
    }

    override suspend fun userExistsByEmail(email: String): Boolean {
        return transaction {
            UserDao.find { UserTable.email eq email }.count() > 0
        }
    }

    private fun UserDao.toUser() = User(
        id = this.id.value,
        email = email,
        password = password,
        full_name = fullName,
        role = role,
    )
}
