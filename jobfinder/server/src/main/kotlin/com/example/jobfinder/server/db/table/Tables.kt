package com.example.jobfinder.server.db.table

import org.jetbrains.exposed.sql.Table

// таблицы базы данных: пользователи, вакансии, резюме

// пользователи
object UsersTable : Table("users") {
    val id = integer("id").autoIncrement()
    val username = varchar("username", 50).uniqueIndex()
    val passwordHash = varchar("password_hash", 60)
    val createdAt = varchar("created_at", 32)

    override val primaryKey = PrimaryKey(id)
}

// вакансии
object VacanciesTable : Table("vacancies") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(UsersTable.id)
    val title = varchar("title", 100)
    val company = varchar("company", 100)
    val city = varchar("city", 100).default("")
    val salaryMin = integer("salary_min").nullable()
    val salaryMax = integer("salary_max").nullable()
    val experience = varchar("experience", 30)
    val schedule = varchar("schedule", 30)
    val description = text("description")
    val status = varchar("status", 20)
    val createdAt = varchar("created_at", 32)
    val updatedAt = varchar("updated_at", 32)

    override val primaryKey = PrimaryKey(id)
}

// резюме
object ResumesTable : Table("resumes") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(UsersTable.id)
    val title = varchar("title", 100)
    val fullName = varchar("full_name", 100)
    val city = varchar("city", 100).default("")
    val salaryDesired = integer("salary_desired").nullable()
    val experienceYears = integer("experience_years").default(0)
    val skills = text("skills")
    val about = text("about")
    val description = text("description").default("")
    val status = varchar("status", 20)
    val createdAt = varchar("created_at", 32)
    val updatedAt = varchar("updated_at", 32)

    override val primaryKey = PrimaryKey(id)
}
