package com.example.jobfinder.server.domain.repository

import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.User
import com.example.jobfinder.server.domain.model.Vacancy

// интерфейсы репозиториев для сервисов
interface UserRepository {
    fun findByUsername(username: String): User?
    fun findById(id: Int): User?
    fun create(username: String, passwordHash: String): User
}

interface VacancyRepository {
    fun create(vacancy: Vacancy): Vacancy
    fun update(vacancy: Vacancy): Boolean
    fun delete(id: Int, userId: Int): Boolean
    fun findById(id: Int): Vacancy?
    // все опубликованные вакансии
    fun findPublished(): List<Vacancy>
    // вакансии пользователя, включая черновики
    fun findByUser(userId: Int): List<Vacancy>
}

interface ResumeRepository {
    fun create(resume: Resume): Resume
    fun update(resume: Resume): Boolean
    fun delete(id: Int, userId: Int): Boolean
    fun findById(id: Int): Resume?
    // все опубликованные резюме
    fun findPublished(): List<Resume>
    // резюме пользователя, включая черновики
    fun findByUser(userId: Int): List<Resume>
}
