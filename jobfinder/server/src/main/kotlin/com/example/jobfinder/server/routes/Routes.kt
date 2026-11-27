package com.example.jobfinder.server.routes

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.di.AppContainer
import com.example.jobfinder.server.dto.UserPrincipal
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.principal
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

// текущий пользователь для защищённых маршрутов
fun ApplicationCall.user(): UserPrincipal =
    principal<UserPrincipal>() ?: throw ApiException.unauthorized("Требуется авторизация")

// все маршруты под префиксом /api
fun Application.configureRouting(container: AppContainer) {
    routing {
        route("/api") {
            authRoutes(container.authService, container.userRepository)
            authenticate("auth") {
                profileRoutes(container.userRepository)
                vacancyRoutes(container.vacancyService)
                resumeRoutes(container.resumeService)
            }
        }
    }
}
