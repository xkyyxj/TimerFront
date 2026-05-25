package org.serpent.timer_front

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "timer_front",
    ) {
        App()
    }
}