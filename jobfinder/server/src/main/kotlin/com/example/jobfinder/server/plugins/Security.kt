package com.example.jobfinder.server.plugins

import com.example.jobfinder.server.di.AppContainer
import com.example.jobfinder.server.dto.UserPrincipal
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.UserPasswordCredential
import io.ktor.server.auth.basic

// аутентификация http basic, пароль сверяется с хешем
fun Application.configureSecurity(container: AppContainer) {
    install(Authentication) {
        basic("auth") {
            realm = "JobFinder"
            validate { credentials: UserPasswordCredential ->
                container.authService
                    .authenticate(credentials.name, credentials.password)
                    ?.let { UserPrincipal(it.id, it.username) }
            }
        }
    }
}
