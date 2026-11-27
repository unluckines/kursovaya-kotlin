package com.example.jobfinder.presentation.board

// общий интерфейс списков доски
interface BoardAdapter {
    fun submitItems(items: List<*>)
}
