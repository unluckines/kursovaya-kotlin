package com.example.jobfinder.server

import com.example.jobfinder.server.di.AppContainer
import com.example.jobfinder.server.plugins.configureSecurity
import com.example.jobfinder.server.plugins.configureSerialization
import com.example.jobfinder.server.plugins.configureStatusPages
import com.example.jobfinder.server.routes.configureRouting
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

// точка входа сервера на порту 8080
fun main() {
    val container = AppContainer()
    embeddedServer(Netty, port = 8080, host = "0.0.0.0") {
        module(container)
    }.start(wait = true)
}

// подключение плагинов и маршрутов
fun Application.module(container: AppContainer) {
    configureSerialization()
    configureSecurity(container)
    configureStatusPages()
    configureRouting(container)
}
