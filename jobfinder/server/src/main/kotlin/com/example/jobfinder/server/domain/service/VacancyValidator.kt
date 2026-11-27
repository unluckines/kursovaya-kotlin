package com.example.jobfinder.server.domain.service

import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.Schedule

// проверка полей вакансии, null если всё корректно
object VacancyValidator {

    const val MAX_TITLE = 100
    const val MAX_COMPANY = 100
    const val MAX_CITY = 100
    const val MAX_DESCRIPTION = 3000
    const val MAX_SALARY = 1_000_000

    fun validate(
        title: String,
        company: String,
        city: String,
        salaryMin: Int?,
        salaryMax: Int?,
        experience: String?,
        schedule: String?
    ): String? {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return "Укажите название должности"
        if (trimmedTitle.length > MAX_TITLE) return "Название должности — до $MAX_TITLE символов"

        val trimmedCompany = company.trim()
        if (trimmedCompany.isEmpty()) return "Укажите название компании"
        if (trimmedCompany.length > MAX_COMPANY) return "Название компании — до $MAX_COMPANY символов"

        if (city.trim().length > MAX_CITY) return "Город — до $MAX_CITY символов"

        for (salary in listOfNotNull(salaryMin, salaryMax)) {
            if (salary < 0 || salary > MAX_SALARY) {
                return "Зарплата должна быть в диапазоне от 0 до $MAX_SALARY рублей"
            }
        }
        if (salaryMin != null && salaryMax != null && salaryMin > salaryMax) {
            return "Зарплата «от» не может быть больше зарплаты «до»"
        }

        if (Experience.fromName(experience) == null) return "Выберите требуемый опыт работы"
        if (Schedule.fromName(schedule) == null) return "Выберите график работы"
        return null
    }
}
