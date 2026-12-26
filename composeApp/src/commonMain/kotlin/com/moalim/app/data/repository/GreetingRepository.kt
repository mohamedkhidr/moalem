package com.moalim.app.data.repository

import com.moalim.app.Platform
import io.ktor.client.HttpClient

interface GreetingRepository {
    fun getPlatformName(): String
    fun getWelcomeMessage(): String
}

class DefaultGreetingRepository(
    private val platform: Platform,
    @Suppress("unused")
    private val httpClient: HttpClient,
) : GreetingRepository {
    override fun getPlatformName(): String = platform.name

    override fun getWelcomeMessage(): String =
        "Welcome to Moalim running on ${platform.name}!"
}
