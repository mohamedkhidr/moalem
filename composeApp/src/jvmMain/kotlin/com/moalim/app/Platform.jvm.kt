package com.moalim.app

class JvmPlatform : Platform {
    override val name: String = "Desktop (Java ${System.getProperty("java.version")})"
}

actual fun getPlatform(): Platform = JvmPlatform()
