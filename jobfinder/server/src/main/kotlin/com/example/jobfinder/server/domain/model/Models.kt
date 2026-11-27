package com.example.jobfinder.server.domain.model

// модели предметной области

// пользователь приложения
data class User(
    val id: Int,
    val username: String,
    val passwordHash: String,
    val createdAt: String
)

// опыт работы (как в фильтрах hh)
enum class Experience(val label: String) {
    NO_EXPERIENCE("Без опыта"),
    FROM_1_TO_3_YEARS("От 1 года до 3 лет"),
    FROM_3_TO_6_YEARS("От 3 до 6 лет"),
    MORE_THAN_6_YEARS("Более 6 лет");

    companion object {
        // значение по имени, null если не распознано
        fun fromName(name: String?): Experience? =
            name?.let { fixed -> entries.firstOrNull { it.name == fixed } }
    }
}

// график работы
enum class Schedule(val label: String) {
    FULL_DAY("Полный день"),
    SHIFT_SCHEDULE("Сменный график"),
    FLEXIBLE_SCHEDULE("Гибкий график"),
    REMOTE_WORK("Удалённая работа"),
    HYBRID_WORK("Гибридный формат");

    companion object {
        fun fromName(name: String?): Schedule? =
            name?.let { fixed -> entries.firstOrNull { it.name == fixed } }
    }
}

// статус публикации: черновик или опубликовано
enum class PublicationStatus(val label: String) {
    PUBLISHED("Опубликовано"),
    DRAFT("Черновик");

    companion object {
        fun fromName(name: String?): PublicationStatus? =
            name?.let { fixed -> entries.firstOrNull { it.name == fixed } }
    }
}

// вакансия - объявление о поиске сотрудника
data class Vacancy(
    val id: Int = 0,
    val userId: Int,
    val authorName: String = "",
    val title: String,
    val company: String,
    val city: String,
    val salaryMin: Int?,
    val salaryMax: Int?,
    val experience: Experience,
    val schedule: Schedule,
    val description: String,
    val status: PublicationStatus,
    val createdAt: String = "",
    val updatedAt: String = ""
)

// резюме - объявление о поиске работы
data class Resume(
    val id: Int = 0,
    val userId: Int,
    val authorName: String = "",
    val title: String,
    val fullName: String,
    val city: String,
    val salaryDesired: Int?,
    val experienceYears: Int,
    val skills: String,
    val about: String,
    val description: String = "",
    val status: PublicationStatus,
    val createdAt: String = "",
    val updatedAt: String = ""
)
