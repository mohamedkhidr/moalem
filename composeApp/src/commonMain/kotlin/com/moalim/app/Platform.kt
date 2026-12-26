package com.moalim.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
