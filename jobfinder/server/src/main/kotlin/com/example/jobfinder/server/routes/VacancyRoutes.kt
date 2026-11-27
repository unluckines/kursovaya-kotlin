package com.example.jobfinder.server.routes

import com.example.jobfinder.server.common.ApiException
import com.example.jobfinder.server.domain.model.Experience
import com.example.jobfinder.server.domain.model.PublicationStatus
import com.example.jobfinder.server.domain.model.Schedule
import com.example.jobfinder.server.domain.service.VacancyService
import com.example.jobfinder.server.dto.VacancyRequest
import com.example.jobfinder.server.dto.toDto
import com.example.jobfinder.server.dto.vacancyExperience
import com.example.jobfinder.server.dto.vacancySchedule
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put

// маршруты вакансий: доска, карточка, свои, создание, правка, удаление
fun Route.vacancyRoutes(service: VacancyService) {
    get("/vacancies") {
        call.user()
        val query = call.request.queryParameters["query"]?.takeIf { it.isNotBlank() }
        val experience = Experience.fromName(call.request.queryParameters["experience"])
        val schedule = Schedule.fromName(call.request.queryParameters["schedule"])
        val salaryFrom = call.request.queryParameters["salaryFrom"]?.toIntOrNull()
        call.respond(service.board(query, experience, schedule, salaryFrom).map { it.toDto() })
    }
    get("/vacancies/{id}") {
        call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор вакансии")
        call.respond(service.get(id).toDto())
    }
    get("/my/vacancies") {
        val principal = call.user()
        call.respond(service.mine(principal.id).map { it.toDto() })
    }
    post("/vacancies") {
        val principal = call.user()
        val request = call.receive<VacancyRequest>()
        val vacancy = service.create(
            userId = principal.id,
            title = request.title,
            company = request.company,
            city = request.city,
            salaryMin = request.salaryMin,
            salaryMax = request.salaryMax,
            experience = vacancyExperience(request.experience),
            schedule = vacancySchedule(request.schedule),
            description = request.description,
            status = request.status()
        )
        call.respond(HttpStatusCode.Created, vacancy.toDto())
    }
    put("/vacancies/{id}") {
        val principal = call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор вакансии")
        val request = call.receive<VacancyRequest>()
        val vacancy = service.update(
            userId = principal.id,
            id = id,
            title = request.title,
            company = request.company,
            city = request.city,
            salaryMin = request.salaryMin,
            salaryMax = request.salaryMax,
            experience = vacancyExperience(request.experience),
            schedule = vacancySchedule(request.schedule),
            description = request.description,
            status = request.status()
        )
        call.respond(vacancy.toDto())
    }
    delete("/vacancies/{id}") {
        val principal = call.user()
        val id = call.parameters["id"]?.toIntOrNull()
            ?: throw ApiException.badRequest("Некорректный идентификатор вакансии")
        service.delete(principal.id, id)
        call.respond(HttpStatusCode.NoContent)
    }
}

// статус публикации из запроса
private fun VacancyRequest.status(): PublicationStatus =
    PublicationStatus.fromName(status)
        ?: throw ApiException.badRequest("Статус должен быть PUBLISHED или DRAFT")
