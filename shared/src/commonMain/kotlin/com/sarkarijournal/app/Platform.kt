package com.sarkarijournal.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
