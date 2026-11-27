package com.example.jobfinder.server.domain.service

import com.example.jobfinder.server.domain.model.User
import com.example.jobfinder.server.domain.repository.UserRepository
import com.example.jobfinder.server.security.PasswordHasher

// регистрация и проверка учётных данных, пароли в bcrypt
class AuthService(private val users: UserRepository) {

    companion object {
        const val MIN_USERNAME = 3
        const val MAX_USERNAME = 30
        const val MIN_PASSWORD = 5
        const val MAX_PASSWORD = 100
        private val USERNAME_REGEX = Regex("^[A-Za-z0-9_.-]+$")
    }

    // регистрация: логин проверяется на длину и уникальность
    fun register(username: String, password: String): User {
        val trimmedLogin = username.trim()
        if (trimmedLogin.length < MIN_USERNAME || trimmedLogin.length > MAX_USERNAME) {
            throw ValidationException(
                "Логин должен содержать от $MIN_USERNAME до $MAX_USERNAME символов"
            )
        }
        if (!USERNAME_REGEX.matches(trimmedLogin)) {
            throw ValidationException(
                "Логин может содержать только латинские буквы, цифры и знаки _ . -"
            )
        }
        if (password.length < MIN_PASSWORD || password.length > MAX_PASSWORD) {
            throw ValidationException(
                "Пароль должен содержать от $MIN_PASSWORD до $MAX_PASSWORD символов"
            )
        }
        if (users.findByUsername(trimmedLogin) != null) {
            throw UsernameTakenException(trimmedLogin)
        }
        return users.create(trimmedLogin, PasswordHasher.hash(password))
    }

    // проверка логина и пароля при входе и каждом запросе
    fun authenticate(username: String, password: String): User? {
        val user = users.findByUsername(username.trim()) ?: return null
        return if (PasswordHasher.verify(password, user.passwordHash)) user else null
    }

    // ошибка проверки данных (http 400)
    class ValidationException(message: String) : Exception(message)

    // логин уже занят (http 409)
    class UsernameTakenException(username: String) :
        Exception("Пользователь с логином \"$username\" уже существует")
}
