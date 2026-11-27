package com.example.jobfinder.server.routes

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.domain.model.PublicationStatus
import com.example.jobfinder.server.domain.service.ResumeService
import com.example.jobfinder.server.dto.ResumeRequest
import com.example.jobfinder.server.dto.toDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put

// маршруты резюме: доска, карточка, свои, создание, правка, удаление
fun Route.resumeRoutes(service: ResumeService) {
    get("/resumes") {
        call.user()
        val query = call.request.queryParameters["query"]?.takeIf { it.isNotBlank() }
        call.respond(service.board(query).map { it.toDto() })
    }
    get("/resumes/{id}") {
        call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор резюме")
        call.respond(service.get(id).toDto())
    }
    get("/my/resumes") {
        val principal = call.user()
        call.respond(service.mine(principal.id).map { it.toDto() })
    }
    post("/resumes") {
        val principal = call.user()
        val request = call.receive<ResumeRequest>()
        val resume = service.create(
            userId = principal.id,
            title = request.title,
            fullName = request.fullName,
            city = request.city,
            salaryDesired = request.salaryDesired,
            experienceYears = request.experienceYears,
            skills = request.skills,
            about = request.about,
            description = request.description,
            status = request.status()
        )
        call.respond(HttpStatusCode.Created, resume.toDto())
    }
    put("/resumes/{id}") {
        val principal = call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор резюме")
        val request = call.receive<ResumeRequest>()
        val resume = service.update(
            userId = principal.id,
            id = id,
            title = request.title,
            fullName = request.fullName,
            city = request.city,
            salaryDesired = request.salaryDesired,
            experienceYears = request.experienceYears,
            skills = request.skills,
            about = request.about,
            description = request.description,
            status = request.status()
        )
        call.respond(resume.toDto())
    }
    delete("/resumes/{id}") {
        val principal = call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор резюме")
        service.delete(principal.id, id)
        call.respond(HttpStatusCode.NoContent)
    }
}

// статус публикации из запроса
private fun ResumeRequest.status(): PublicationStatus =
    PublicationStatus.fromName(status)
        ?: throw ApiException.badRequest("Статус должен быть PUBLISHED или DRAFT")
