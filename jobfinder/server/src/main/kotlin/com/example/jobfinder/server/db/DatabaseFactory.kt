package com.example.jobfinder.server.db

import com.example.jobfinder.server.db.table.ResumesTable
import com.example.jobfinder.server.db.table.UsersTable
import com.example.jobfinder.server.db.table.VacanciesTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// подключение sqlite: данные хранятся в файле jobfinder.db, схема создаётся при старте
object DatabaseFactory {

    private const val DB_DRIVER = "org.sqlite.JDBC"
    private const val DB_URL = "jdbc:sqlite:jobfinder.db"

    private val timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun now(): String = LocalDateTime.now().format(timeFormatter)

    fun init(): Database {
        val config = HikariConfig().apply {
            driverClassName = DB_DRIVER
            jdbcUrl = DB_URL
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_SERIALIZABLE"
            connectionInitSql = "PRAGMA foreign_keys = ON"
            validate()
        }
        val dataSource = HikariDataSource(config)
        val database = Database.connect(dataSource)

        transaction(database) {
            SchemaUtils.createMissingTablesAndColumns(UsersTable, VacanciesTable, ResumesTable)
        }
        return database
    }
}
