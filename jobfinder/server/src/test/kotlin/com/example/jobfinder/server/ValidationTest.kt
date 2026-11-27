package com.example.jobfinder.server

import com.example.jobfinder.server.domain.model.User
import com.example.jobfinder.server.domain.repository.UserRepository
import com.example.jobfinder.server.domain.service.AuthService
import com.example.jobfinder.server.domain.service.ResumeValidator
import com.example.jobfinder.server.domain.service.VacancyValidator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

// тесты валидации
class ValidationTest {

    // вакансии

    @Test
    fun `корректная вакансия проходит проверку`() {
        assertNull(
            VacancyValidator.validate(
                title = "Разработчик Android",
                company = "ТехноПром",
                city = "Москва",
                salaryMin = 100000,
                salaryMax = 200000,
                experience = "FROM_1_TO_3_YEARS",
                schedule = "FULL_DAY"
            )
        )
    }

    @Test
    fun `пустое название должности отклоняется`() {
        val error = VacancyValidator.validate("", "Компания", "", null, null, "NO_EXPERIENCE", "FULL_DAY")
        assertEquals("Укажите название должности", error)
    }

    @Test
    fun `пустая компания отклоняется`() {
        val error = VacancyValidator.validate("Тестировщик", "   ", "", null, null, "NO_EXPERIENCE", "REMOTE_WORK")
        assertEquals("Укажите название компании", error)
    }

    @Test
    fun `зарплата отрицательная отклоняется`() {
        val error = VacancyValidator.validate("Юрист", "Компания", "Казань", -1, null, "FROM_3_TO_6_YEARS", "FULL_DAY")
        assertTrue(error!!.contains("диапазоне"))
    }

    @Test
    fun `зарплата от больше зарплаты до отклоняется`() {
        val error = VacancyValidator.validate("Юрист", "Компания", "Казань", 300000, 100000, "FROM_3_TO_6_YEARS", "FULL_DAY")
        assertTrue(error!!.contains("не может быть больше"))
    }

    @Test
    fun `неизвестный график работы отклоняется`() {
        val error = VacancyValidator.validate("Дизайнер", "Студия", "", null, null, "NO_EXPERIENCE", "НОЧЬЮ")
        assertEquals("Выберите график работы", error)
    }

    @Test
    fun `слишком длинное название отклоняется`() {
        val error = VacancyValidator.validate("А".repeat(101), "Компания", "", null, null, "NO_EXPERIENCE", "FULL_DAY")
        assertTrue(error!!.contains("100 символов"))
    }

    // резюме

    @Test
    fun `корректное резюме проходит проверку`() {
        assertNull(
            ResumeValidator.validate(
                title = "Разработчик Android",
                fullName = "Иванов Иван Иванович",
                city = "Санкт-Петербург",
                salaryDesired = 150000,
                experienceYears = 3,
                skills = "Kotlin, Retrofit",
                about = "Разрабатываю мобильные приложения"
            )
        )
    }

    @Test
    fun `резюме без ФИО отклоняется`() {
        val error = ResumeValidator.validate("Менеджер", "", "Москва", null, 0, "", "")
        assertEquals("Укажите ФИО", error)
    }

    @Test
    fun `отрицательный опыт работы отклоняется`() {
        val error = ResumeValidator.validate("Менеджер", "Петров Пётр", "Сочи", null, -2, "", "")
        assertTrue(error!!.contains("от 0 до"))
    }

    @Test
    fun `слишком высокая зарплата отклоняется`() {
        val error = ResumeValidator.validate("Аналитик", "Сидоров Сидор", "", 2_000_000, 1, "", "")
        assertTrue(error!!.contains("диапазоне"))
    }

    @Test
    fun `слишком длинное описание резюме отклоняется`() {
        val error = ResumeValidator.validate(
            "Аналитик", "Сидоров Сидор", "", null, 1, "", "",
            description = "К".repeat(3001)
        )
        assertTrue(error!!.contains("Описание"))
    }

    // учётные данные

    private class FakeUserRepository : UserRepository {
        val storage = mutableMapOf<String, User>()
        override fun findByUsername(username: String): User? = storage[username]
        override fun findById(id: Int): User? = storage.values.firstOrNull { it.id == id }
        override fun create(username: String, passwordHash: String): User {
            val user = User(storage.size + 1, username, passwordHash, "2026-01-01 10:00:00")
            storage[username] = user
            return user
        }
    }

    @Test
    fun `регистрация корректных данных создаёт пользователя`() {
        val service = AuthService(FakeUserRepository())
        val user = service.register("ivanov", "secret123")
        assertEquals("ivanov", user.username)
        assertNotNull(user.passwordHash)
    }

    @Test
    fun `короткий логин отклоняется`() {
        val service = AuthService(FakeUserRepository())
        val error = assertFailsValidation(service, "ab", "secret123")
        assertTrue(error.contains("от 3 до 30"))
    }

    @Test
    fun `логин с недопустимыми символами отклоняется`() {
        val service = AuthService(FakeUserRepository())
        val error = assertFailsValidation(service, "иван!!", "secret123")
        assertTrue(error.contains("латинские буквы"))
    }

    @Test
    fun `короткий пароль отклоняется`() {
        val service = AuthService(FakeUserRepository())
        val error = assertFailsValidation(service, "ivanov", "123")
        assertTrue(error.contains("от 5 до 100"))
    }

    @Test
    fun `повторный логин отклоняется`() {
        val service = AuthService(FakeUserRepository())
        service.register("ivanov", "secret123")
        try {
            service.register("ivanov", "another123")
            throw IllegalStateException("Ожидалось исключение занятого логина")
        } catch (e: AuthService.UsernameTakenException) {
            assertTrue(e.message!!.contains("уже существует"))
        }
    }

    @Test
    fun `аутентификация верными данными возвращает пользователя`() {
        val service = AuthService(FakeUserRepository())
        service.register("ivanov", "secret123")
        assertNotNull(service.authenticate("ivanov", "secret123"))
        assertNull(service.authenticate("ivanov", "wrong-password"))
        assertNull(service.authenticate("ghost", "secret123"))
    }

    private fun assertFailsValidation(service: AuthService, username: String, password: String): String =
        try {
            service.register(username, password)
            throw IllegalStateException("Ожидалось исключение валидации")
        } catch (e: AuthService.ValidationException) {
            e.message ?: ""
        }
}
