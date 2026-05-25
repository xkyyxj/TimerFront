package org.serpent.timer_front

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform