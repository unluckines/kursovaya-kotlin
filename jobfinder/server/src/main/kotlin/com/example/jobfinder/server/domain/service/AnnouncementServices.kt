package com.example.jobfinder.server.domain.service

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.PublicationStatus
import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.model.Vacancy
import com.example.jobfinder.server.domain.repository.ResumeRepository
import com.example.jobfinder.server.domain.repository.VacancyRepository

// сервис объявлений: доски, создание, правка, удаление, статусы
class VacancyService(private val vacancies: VacancyRepository) {

    // доска вакансий: поиск и фильтры
    fun board(
        query: String?,
        experience: Experience?,
        schedule: Schedule?,
        salaryFrom: Int?
    ): List<Vacancy> = VacancyFilter.apply(vacancies.findPublished(), query, experience, schedule, salaryFrom)

    // свои вакансии, включая черновики
    fun mine(userId: Int): List<Vacancy> =
        vacancies.findByUser(userId).sortedByDescending { it.createdAt }

    fun get(id: Int): Vacancy =
        vacancies.findById(id) ?: throw ApiException.notFound("Вакансия не найдена")

    // создание вакансии или черновика
    fun create(
        userId: Int,
        title: String,
        company: String,
        city: String,
        salaryMin: Int?,
        salaryMax: Int?,
        experience: Experience,
        schedule: Schedule,
        description: String,
        status: PublicationStatus
    ): Vacancy {
        VacancyValidator.validate(
            title, company, city, salaryMin, salaryMax, experience.name, schedule.name
        )?.let { throw ApiException.badRequest(it) }
        val now = DatabaseTime.now()
        return vacancies.create(
            Vacancy(
                userId = userId,
                title = title.trim(),
                company = company.trim(),
                city = city.trim(),
                salaryMin = salaryMin,
                salaryMax = salaryMax,
                experience = experience,
                schedule = schedule,
                description = description.trim(),
                status = status,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    // правка вакансии, только у автора
    fun update(
        userId: Int,
        id: Int,
        title: String,
        company: String,
        city: String,
        salaryMin: Int?,
        salaryMax: Int?,
        experience: Experience,
        schedule: Schedule,
        description: String,
        status: PublicationStatus
    ): Vacancy {
        val existing = vacancies.findById(id)
            ?: throw ApiException.notFound("Вакансия не найдена")
        if (existing.userId != userId) {
            throw ApiException.forbidden("Можно изменять только свои вакансии")
        }
        VacancyValidator.validate(
            title, company, city, salaryMin, salaryMax, experience.name, schedule.name
        )?.let { throw ApiException.badRequest(it) }
        val updated = existing.copy(
            title = title.trim(),
            company = company.trim(),
            city = city.trim(),
            salaryMin = salaryMin,
            salaryMax = salaryMax,
            experience = experience,
            schedule = schedule,
            description = description.trim(),
            status = status,
            updatedAt = DatabaseTime.now()
        )
        vacancies.update(updated)
        return updated
    }

    // удаление вакансии, только у автора
    fun delete(userId: Int, id: Int) {
        val deleted = vacancies.delete(id, userId)
        if (!deleted) throw ApiException.notFound("Вакансия не найдена или принадлежит другому пользователю")
    }
}

class ResumeService(private val resumes: ResumeRepository) {

    // доска резюме: поиск по словам
    fun board(query: String?): List<Resume> = ResumeFilter.apply(resumes.findPublished(), query)

    // свои резюме, включая черновики
    fun mine(userId: Int): List<Resume> =
        resumes.findByUser(userId).sortedByDescending { it.createdAt }

    fun get(id: Int): Resume =
        resumes.findById(id) ?: throw ApiException.notFound("Резюме не найдено")

    // создание резюме или черновика
    fun create(
        userId: Int,
        title: String,
        fullName: String,
        city: String,
        salaryDesired: Int?,
        experienceYears: Int,
        skills: String,
        about: String,
        description: String,
        status: PublicationStatus
    ): Resume {
        ResumeValidator.validate(title, fullName, city, salaryDesired, experienceYears, skills, about, description)
            ?.let { throw ApiException.badRequest(it) }
        val now = DatabaseTime.now()
        return resumes.create(
            Resume(
                userId = userId,
                title = title.trim(),
                fullName = fullName.trim(),
                city = city.trim(),
                salaryDesired = salaryDesired,
                experienceYears = experienceYears,
                skills = skills.trim(),
                about = about.trim(),
                description = description.trim(),
                status = status,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    // правка резюме, только у автора
    fun update(
        userId: Int,
        id: Int,
        title: String,
        fullName: String,
        city: String,
        salaryDesired: Int?,
        experienceYears: Int,
        skills: String,
        about: String,
        description: String,
        status: PublicationStatus
    ): Resume {
        val existing = resumes.findById(id)
            ?: throw ApiException.notFound("Резюме не найдено")
        if (existing.userId != userId) {
            throw ApiException.forbidden("Можно изменять только свои резюме")
        }
        ResumeValidator.validate(title, fullName, city, salaryDesired, experienceYears, skills, about, description)
            ?.let { throw ApiException.badRequest(it) }
        val updated = existing.copy(
            title = title.trim(),
            fullName = fullName.trim(),
            city = city.trim(),
            salaryDesired = salaryDesired,
            experienceYears = experienceYears,
            skills = skills.trim(),
            about = about.trim(),
            description = description.trim(),
            status = status,
            updatedAt = DatabaseTime.now()
        )
        resumes.update(updated)
        return updated
    }

    // удаление резюме, только у автора
    fun delete(userId: Int, id: Int) {
        val deleted = resumes.delete(id, userId)
        if (!deleted) throw ApiException.notFound("Резюме не найдено или принадлежит другому пользователю")
    }
}

// время для отметок создания и изменения
object DatabaseTime {
    fun now(): String = com.example.jobfinder.server.db.DatabaseFactory.now()
}
