package com.example.jobfinder.data

import android.content.Context
import com.example.jobfinder.data.remote.ApiClient
import com.example.jobfinder.data.remote.JobApi

// общие зависимости клиента в одном месте
object Graph {

    lateinit var session: SessionStore
        private set

    val api: JobApi by lazy { ApiClient.create(session) }

    val repository: JobRepository by lazy { JobRepository(api) }

    fun init(context: Context) {
        session = SessionStore(context)
    }
}
