package com.example.jobfinder.server.routes

import com.example.jobfinder.server.domain.service.AuthService
import com.example.jobfinder.server.domain.repository.UserRepository
import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.dto.RegisterRequest
import com.example.jobfinder.server.dto.toDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post

// регистрация и вход
fun Route.authRoutes(auth: AuthService, users: UserRepository) {
    post("/register") {
        val request = call.receive<RegisterRequest>()
        val user = auth.register(request.username, request.password)
        call.respond(HttpStatusCode.Created, user.toDto())
    }
    authenticate("auth") {
        post("/login") {
            val principal = call.user()
            val profile = users.findById(principal.id)
                ?: throw ApiException.unauthorized("Пользователь не найден")
            call.respond(profile.toDto())
        }
    }
}
