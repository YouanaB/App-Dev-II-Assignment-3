package com.example.mealmateapp


interface Platform {
    val name: String
}

expect fun getPlatform(): Platform