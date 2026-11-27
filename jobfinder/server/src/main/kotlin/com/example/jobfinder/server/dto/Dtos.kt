package com.example.jobfinder.server.dto

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.model.User
import com.example.jobfinder.server.domain.model.Vacancy
import io.ktor.server.auth.Principal
import kotlinx.serialization.Serializable

// пользователь из заголовка авторизации
data class UserPrincipal(val id: Int, val username: String) : Principal

// запросы

@Serializable
data class RegisterRequest(val username: String, val password: String)

@Serializable
data class VacancyRequest(
    val title: String,
    val company: String,
    val city: String = "",
    val salaryMin: Int? = null,
    val salaryMax: Int? = null,
    val experience: String,
    val schedule: String,
    val description: String = "",
    val status: String
)

@Serializable
data class ResumeRequest(
    val title: String,
    val fullName: String,
    val city: String = "",
    val salaryDesired: Int? = null,
    val experienceYears: Int = 0,
    val skills: String = "",
    val about: String = "",
    val description: String = "",
    val status: String
)

// ответы

@Serializable
data class ErrorResponse(val message: String)

@Serializable
data class UserDto(
    val id: Int,
    val username: String,
    val createdAt: String
)

@Serializable
data class VacancyDto(
    val id: Int,
    val userId: Int,
    val authorName: String,
    val title: String,
    val company: String,
    val city: String,
    val salaryMin: Int? = null,
    val salaryMax: Int? = null,
    val experience: String,
    val schedule: String,
    val description: String,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class ResumeDto(
    val id: Int,
    val userId: Int,
    val authorName: String,
    val title: String,
    val fullName: String,
    val city: String,
    val salaryDesired: Int? = null,
    val experienceYears: Int,
    val skills: String,
    val about: String,
    val description: String = "",
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

// модели -> dto

fun User.toDto() = UserDto(id, username, createdAt)

fun Vacancy.toDto() = VacancyDto(
    id = id,
    userId = userId,
    authorName = authorName,
    title = title,
    company = company,
    city = city,
    salaryMin = salaryMin,
    salaryMax = salaryMax,
    experience = experience.name,
    schedule = schedule.name,
    description = description,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Resume.toDto() = ResumeDto(
    id = id,
    userId = userId,
    authorName = authorName,
    title = title,
    fullName = fullName,
    city = city,
    salaryDesired = salaryDesired,
    experienceYears = experienceYears,
    skills = skills,
    about = about,
    description = description,
    status = status.name,
    createdAt = createdAt,
    updatedAt = updatedAt
)

// разбираем название опыта из запроса
fun vacancyExperience(name: String?): Experience =
    Experience.fromName(name)
        ?: throw ApiException.badRequest("Выберите требуемый опыт работы")

// разбираем название графика из запроса
fun vacancySchedule(name: String?): Schedule =
    Schedule.fromName(name)
        ?: throw ApiException.badRequest("Выберите график работы")
