package com.example.memorygame

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform