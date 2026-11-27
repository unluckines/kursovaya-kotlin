package com.example.jobfinder.server.di

import com.example.jobfinder.server.data.repository.ResumeRepositoryImpl
import com.example.jobfinder.server.data.repository.UserRepositoryImpl
import com.example.jobfinder.server.data.repository.VacancyRepositoryImpl
import com.example.jobfinder.server.db.DatabaseFactory
import com.example.jobfinder.server.domain.repository.ResumeRepository
import com.example.jobfinder.server.domain.repository.UserRepository
import com.example.jobfinder.server.domain.repository.VacancyRepository
import com.example.jobfinder.server.domain.service.AuthService
import com.example.jobfinder.server.domain.service.ResumeService
import com.example.jobfinder.server.domain.service.VacancyService
import org.jetbrains.exposed.sql.Database

// сборка всех зависимостей сервера
class AppContainer {

    private val database: Database = DatabaseFactory.init()

    // данные
    val userRepository: UserRepository = UserRepositoryImpl(database)
    val vacancyRepository: VacancyRepository = VacancyRepositoryImpl(database)
    val resumeRepository: ResumeRepository = ResumeRepositoryImpl(database)

    // сервисы
    val authService = AuthService(userRepository)
    val vacancyService = VacancyService(vacancyRepository)
    val resumeService = ResumeService(resumeRepository)
}
