package com.example.jobfinder.data

import com.example.jobfinder.data.remote.JobApi
import com.example.jobfinder.data.remote.HttpError
import com.example.jobfinder.data.remote.dto.RegisterRequestDto
import com.example.jobfinder.data.remote.dto.ResumeDto
import com.example.jobfinder.data.remote.dto.ResumeRequestDto
import com.example.jobfinder.data.remote.dto.UserDto
import com.example.jobfinder.data.remote.dto.VacancyDto
import com.example.jobfinder.data.remote.dto.VacancyRequestDto
import retrofit2.Response

// репозиторий: оборачивает сетевые вызовы в Result
class JobRepository(private val api: JobApi) {

    // вход и профиль
    suspend fun register(username: String, password: String): Result<UserDto> =
        runCatching { api.register(RegisterRequestDto(username, password)) }

    suspend fun login(): Result<UserDto> =
        runCatching { api.login() }

    suspend fun profile(): Result<UserDto> =
        runCatching { api.profile() }

    // вакансии
    suspend fun vacancies(
        query: String? = null,
        experience: String? = null,
        schedule: String? = null,
        salaryFrom: Int? = null
    ): Result<List<VacancyDto>> =
        runCatching { api.vacancies(query, experience, schedule, salaryFrom) }

    suspend fun vacancy(id: Int): Result<VacancyDto> =
        runCatching { api.vacancy(id) }

    suspend fun myVacancies(): Result<List<VacancyDto>> =
        runCatching { api.myVacancies() }

    suspend fun createVacancy(request: VacancyRequestDto): Result<VacancyDto> =
        runCatching { api.createVacancy(request) }

    suspend fun updateVacancy(id: Int, request: VacancyRequestDto): Result<VacancyDto> =
        runCatching { api.updateVacancy(id, request) }

    suspend fun deleteVacancy(id: Int): Result<Unit> =
        runCatching { requireSuccess(api.deleteVacancy(id)) }

    // резюме
    suspend fun resumes(query: String? = null): Result<List<ResumeDto>> =
        runCatching { api.resumes(query) }

    suspend fun resume(id: Int): Result<ResumeDto> =
        runCatching { api.resume(id) }

    suspend fun myResumes(): Result<List<ResumeDto>> =
        runCatching { api.myResumes() }

    suspend fun createResume(request: ResumeRequestDto): Result<ResumeDto> =
        runCatching { api.createResume(request) }

    suspend fun updateResume(id: Int, request: ResumeRequestDto): Result<ResumeDto> =
        runCatching { api.updateResume(id, request) }

    suspend fun deleteResume(id: Int): Result<Unit> =
        runCatching { requireSuccess(api.deleteResume(id)) }

    private fun requireSuccess(response: Response<Unit>) {
        if (!response.isSuccessful) {
            throw HttpError(response.code(), response.errorBody()?.string())
        }
    }
}
