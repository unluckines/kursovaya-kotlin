package com.example.jobfinder.data.remote.dto

import kotlinx.serialization.Serializable

// запросы

@Serializable
data class RegisterRequestDto(val username: String, val password: String)

@Serializable
data class VacancyRequestDto(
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
data class ResumeRequestDto(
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
data class ErrorResponseDto(val message: String)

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
