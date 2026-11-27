package com.example.jobfinder.server.domain.service

import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.model.Vacancy

// поиск и фильтрация досок: поиск работает вместе с фильтрами
object VacancyFilter {

    // отбор вакансий по запросу и фильтрам
    fun apply(
        vacancies: List<Vacancy>,
        query: String?,
        experience: Experience?,
        schedule: Schedule?,
        salaryFrom: Int?
    ): List<Vacancy> =
        vacancies.filter { vacancy ->
            matchesQuery(vacancy, query) &&
                (experience == null || vacancy.experience == experience) &&
                (schedule == null || vacancy.schedule == schedule) &&
                (salaryFrom == null || offeredSalary(vacancy) >= salaryFrom)
        }

    // сравниваем с верхней границей зарплатной вилки
    fun offeredSalary(vacancy: Vacancy): Int =
        vacancy.salaryMax ?: vacancy.salaryMin ?: 0

    // все слова запроса должны встретиться в тексте объявления
    fun matchesQuery(vacancy: Vacancy, query: String?): Boolean {
        val words = query?.trim()?.lowercase()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }
            ?: return true
        if (words.isEmpty()) return true
        val haystack = buildString {
            append(vacancy.title.lowercase()); append(' ')
            append(vacancy.company.lowercase()); append(' ')
            append(vacancy.city.lowercase()); append(' ')
            append(vacancy.description.lowercase())
        }
        return words.all { haystack.contains(it) }
    }
}

// поиск и фильтрация резюме
object ResumeFilter {

    fun apply(resumes: List<Resume>, query: String?): List<Resume> =
        resumes.filter { matchesQuery(it, query) }

    // поиск по должности, фио, городу и тексту резюме
    fun matchesQuery(resume: Resume, query: String?): Boolean {
        val words = query?.trim()?.lowercase()?.split(Regex("\\s+"))?.filter { it.isNotEmpty() }
            ?: return true
        if (words.isEmpty()) return true
        val haystack = buildString {
            append(resume.title.lowercase()); append(' ')
            append(resume.fullName.lowercase()); append(' ')
            append(resume.city.lowercase()); append(' ')
            append(resume.skills.lowercase()); append(' ')
            append(resume.about.lowercase()); append(' ')
            append(resume.description.lowercase())
        }
        return words.all { haystack.contains(it) }
    }
}
