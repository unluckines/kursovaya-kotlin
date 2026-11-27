package com.example.jobfinder.server.data.repository

import com.example.jobfinder.server.db.DatabaseFactory
import com.example.jobfinder.server.db.table.UsersTable
import com.example.jobfinder.server.domain.model.User
import com.example.jobfinder.server.domain.repository.UserRepository
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

// репозиторий пользователей на sqlite (Exposed)
class UserRepositoryImpl(private val database: Database) : UserRepository {

    override fun findByUsername(username: String): User? = transaction(database) {
        UsersTable.selectAll()
            .where { UsersTable.username eq username }
            .firstOrNull()
            ?.toUser()
    }

    override fun findById(id: Int): User? = transaction(database) {
        UsersTable.selectAll()
            .where { UsersTable.id eq id }
            .firstOrNull()
            ?.toUser()
    }

    override fun create(username: String, passwordHash: String): User = transaction(database) {
        val now = DatabaseFactory.now()
        val inserted = UsersTable.insert {
            it[UsersTable.username] = username
            it[UsersTable.passwordHash] = passwordHash
            it[createdAt] = now
        }
        User(
            id = inserted[UsersTable.id],
            username = username,
            passwordHash = passwordHash,
            createdAt = now
        )
    }

    private fun org.jetbrains.exposed.sql.ResultRow.toUser() = User(
        id = this[UsersTable.id],
        username = this[UsersTable.username],
        passwordHash = this[UsersTable.passwordHash],
        createdAt = this[UsersTable.createdAt]
    )
}
