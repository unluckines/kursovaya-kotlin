package com.example.jobfinder.server.routes

import com.example.jobfinder.server.domain.repository.UserRepository
import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.dto.toDto
import io.ktor.server.application.call
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

// данные учётной записи текущего пользователя
fun Route.profileRoutes(users: UserRepository) {
    get("/profile") {
        val principal = call.user()
        val profile = users.findById(principal.id)
            ?: throw ApiException.unauthorized("Пользователь не найден")
        call.respond(profile.toDto())
    }
}
