package com.example.jobfinder.server.plugins

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.domain.service.AuthService
import com.example.jobfinder.server.dto.ErrorResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

// бизнес-ошибки возвращают код и сообщение, остальное - 500
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ApiException> { call, cause ->
            call.respond(cause.status, ErrorResponse(cause.message ?: "Ошибка обработки запроса"))
        }
        exception<AuthService.ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse(cause.message ?: "Некорректные данные"))
        }
        exception<AuthService.UsernameTakenException> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ErrorResponse(cause.message ?: "Логин занят"))
        }
        exception<Throwable> { call, cause ->
            call.application.log.error("Непредвиденная ошибка", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorResponse("Внутренняя ошибка сервера")
            )
        }
    }
}
