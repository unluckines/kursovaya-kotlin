package com.example.jobfinder.server.common

import io.ktor.http.HttpStatusCode

// бизнес-ошибка с http-кодом и сообщением
class ApiException(val status: HttpStatusCode, message: String) : Exception(message) {

    companion object {
        fun badRequest(message: String) = ApiException(HttpStatusCode.BadRequest, message)
        fun unauthorized(message: String) = ApiException(HttpStatusCode.Unauthorized, message)
        fun forbidden(message: String) = ApiException(HttpStatusCode.Forbidden, message)
        fun notFound(message: String) = ApiException(HttpStatusCode.NotFound, message)
        fun conflict(message: String) = ApiException(HttpStatusCode.Conflict, message)
    }
}
