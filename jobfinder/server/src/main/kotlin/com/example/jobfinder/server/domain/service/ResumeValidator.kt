package com.example.jobfinder.server.domain.service

// проверка полей резюме, null если всё корректно
object ResumeValidator {

    const val MAX_TITLE = 100
    const val MAX_FULL_NAME = 100
    const val MAX_CITY = 100
    const val MAX_SKILLS = 500
    const val MAX_ABOUT = 3000
    const val MAX_DESCRIPTION = 3000
    const val MAX_EXPERIENCE_YEARS = 60
    const val MAX_SALARY = 1_000_000

    fun validate(
        title: String,
        fullName: String,
        city: String,
        salaryDesired: Int?,
        experienceYears: Int,
        skills: String,
        about: String,
        description: String = ""
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return "Укажите желаемую должность"
        if (trimmedTitle.length > MAX_TITLE) return "Желаемая должность — до $MAX_TITLE символов"

        val trimmedName = fullName.trim()
        if (trimmedName.isEmpty()) return "Укажите ФИО"
        if (trimmedName.length > MAX_FULL_NAME) return "ФИО — до $MAX_FULL_NAME символов"

        if (city.trim().length > MAX_CITY) return "Город — до $MAX_CITY символов"

        if (experienceYears < 0 || experienceYears > MAX_EXPERIENCE_YEARS) {
            return "Опыт работы должен быть в диапазоне от 0 до $MAX_EXPERIENCE_YEARS лет"
        }
        salaryDesired?.let {
            if (it < 0 || it > MAX_SALARY) {
                return "Желаемая зарплата должна быть в диапазоне от 0 до $MAX_SALARY рублей"
            }
        }
        if (skills.length > MAX_SKILLS) return "Навыки — до $MAX_SKILLS символов"
        if (about.length > MAX_ABOUT) return "Раздел «О себе» — до $MAX_ABOUT символов"
        if (description.length > MAX_DESCRIPTION) return "Описание — до $MAX_DESCRIPTION символов"
        return null
    }
}
