package com.example.jobfinder

import android.app.Application
import com.example.jobfinder.data.Graph

// инициализация зависимостей клиента
class App : Application() {

    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}
