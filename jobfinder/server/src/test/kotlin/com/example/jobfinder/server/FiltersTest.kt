package com.example.jobfinder.server

import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.PublicationStatus
import com.example.jobfinder.server.domain.model.Resume
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.model.Vacancy
import com.example.jobfinder.server.domain.service.ResumeFilter
import com.example.jobfinder.server.domain.service.VacancyFilter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

// тесты поиска и фильтрации
class FiltersTest {

    private fun vacancy(
        id: Int,
        title: String,
        company: String = "ТехноПром",
        city: String = "Москва",
        salaryMin: Int? = null,
        salaryMax: Int? = null,
        experience: Experience = Experience.NO_EXPERIENCE,
        schedule: Schedule = Schedule.FULL_DAY,
        description: String = "Обязанности будут обсуждаться на собеседовании"
    ) = Vacancy(
        id = id, userId = 1, authorName = "employer",
        title = title, company = company, city = city,
        salaryMin = salaryMin, salaryMax = salaryMax,
        experience = experience, schedule = schedule,
        description = description,
        status = PublicationStatus.PUBLISHED
    )

    private val board = listOf(
        vacancy(1, "Разработчик Android", salaryMin = 100000, salaryMax = 200000,
            experience = Experience.FROM_1_TO_3_YEARS, schedule = Schedule.FULL_DAY),
        vacancy(2, "Менеджер по продажам", company = "ТоргСервис", city = "Казань",
            salaryMin = 60000, experience = Experience.NO_EXPERIENCE, schedule = Schedule.SHIFT_SCHEDULE,
            description = "Продажа услуг связи, работа с клиентами"),
        vacancy(3, "Разработчик Kotlin", company = "Финтех", city = "Санкт-Петербург",
            salaryMax = 250000, experience = Experience.FROM_3_TO_6_YEARS, schedule = Schedule.REMOTE_WORK)
    )

    // поиск по словам

    @Test
    fun `поиск по слову из названия должности`() {
        val result = VacancyFilter.apply(board, "разработчик", null, null, null)
        assertEquals(listOf(1, 3), result.map { it.id })
    }

    @Test
    fun `поиск по слову из описания вакансии`() {
        val result = VacancyFilter.apply(board, "клиентами", null, null, null)
        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun `поиск по нескольким словам возвращает совпадения по всем словам`() {
        val result = VacancyFilter.apply(board, "android москва", null, null, null)
        assertEquals(listOf(1), result.map { it.id })
        assertTrue(VacancyFilter.apply(board, "android казань", null, null, null).isEmpty())
    }

    @Test
    fun `поиск не зависит от регистра символов`() {
        val result = VacancyFilter.apply(board, "ФИНТЕХ", null, null, null)
        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun `пустой поиск возвращает все вакансии`() {
        assertEquals(3, VacancyFilter.apply(board, "", null, null, null).size)
        assertEquals(3, VacancyFilter.apply(board, null, null, null, null).size)
    }

    // фильтры

    @Test
    fun `фильтр по опыту работы`() {
        val result = VacancyFilter.apply(board, null, Experience.FROM_3_TO_6_YEARS, null, null)
        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun `фильтр по графику работы`() {
        val result = VacancyFilter.apply(board, null, null, Schedule.REMOTE_WORK, null)
        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun `фильтр по зарплате отбрасывает вакансии с меньшей вилкой`() {
        val result = VacancyFilter.apply(board, null, null, null, 150000)
        assertEquals(listOf(1, 3), result.map { it.id })
        val higher = VacancyFilter.apply(board, null, null, null, 260000)
        assertTrue(higher.isEmpty())
    }

    // поиск вместе с фильтрами

    @Test
    fun `поиск и фильтры применяются одновременно`() {
        val result = VacancyFilter.apply(
            board, "разработчик", Experience.FROM_3_TO_6_YEARS, Schedule.REMOTE_WORK, null
        )
        assertEquals(listOf(3), result.map { it.id })
    }

    @Test
    fun `поиск без совпадений с фильтром возвращает пустой список`() {
        val result = VacancyFilter.apply(
            board, "менеджер", Experience.FROM_3_TO_6_YEARS, null, null
        )
        assertTrue(result.isEmpty())
    }

    // поиск резюме

    private fun resume(
        id: Int,
        title: String,
        fullName: String,
        city: String = "Москва",
        skills: String = "Kotlin, Android SDK",
        about: String = "Ищу работу в продуктовой команде",
        description: String = ""
    ) = Resume(
        id = id, userId = 2, authorName = "seeker",
        title = title, fullName = fullName, city = city,
        salaryDesired = 120000, experienceYears = 2,
        skills = skills, about = about, description = description,
        status = PublicationStatus.PUBLISHED
    )

    private val resumeBoard = listOf(
        resume(1, "Разработчик Android", "Иванов Иван"),
        resume(2, "Менеджер проектов", "Петрова Анна", city = "Новосибирск",
            skills = "Agile, Jira", about = "Управление командой разработки"),
        resume(3, "Тестировщик", "Сидоров Сидор", city = "Москва",
            skills = "Postman, Selenium")
    )

    @Test
    fun `поиск резюме по навыку`() {
        val result = ResumeFilter.apply(resumeBoard, "kotlin")
        assertEquals(listOf(1), result.map { it.id })
    }

    @Test
    fun `поиск резюме по слову из раздела о себе`() {
        val result = ResumeFilter.apply(resumeBoard, "управление")
        assertEquals(listOf(2), result.map { it.id })
    }

    @Test
    fun `поиск резюме по описанию с контактами`() {
        val board = listOf(
            resume(1, "Разработчик Android", "Иванов Иван",
                description = "Пишите в Telegram: @ivanov_dev или на почту"),
            resume(2, "Тестировщик", "Петрова Анна")
        )
        val result = ResumeFilter.apply(board, "telegram")
        assertEquals(listOf(1), result.map { it.id })
    }

    @Test
    fun `поиск резюме по нескольким словам`() {
        val result = ResumeFilter.apply(resumeBoard, "тестировщик москва")
        assertEquals(listOf(3), result.map { it.id })
        assertFalse(result.isNotEmpty() && result.first().id != 3)
    }

    @Test
    fun `пустой поиск резюме возвращает все резюме`() {
        assertEquals(3, ResumeFilter.apply(resumeBoard, null).size)
        assertEquals(3, ResumeFilter.apply(resumeBoard, "   ").size)
    }
}
