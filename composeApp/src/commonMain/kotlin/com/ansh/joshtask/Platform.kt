package com.ansh.joshtask

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform