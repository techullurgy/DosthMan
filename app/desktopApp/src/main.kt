package com.techullurgy.dosthman

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.techullurgy.dosthman.shared.App
import com.techullurgy.dosthman.shared.brand.SplashScreen
import kotlinx.coroutines.delay

private const val SPLASH_MILLIS = 1200L

fun main() = application {
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(SPLASH_MILLIS)
        showSplash = false
    }

    val icon = remember { BitmapPainter(useResource("icon.png", ::loadImageBitmap)) }

    val windowState = rememberWindowState(
        position = WindowPosition.Aligned(Alignment.Center),
        size = DpSize(1200.dp, 800.dp),
    )

    // The main window is composed right away but stays hidden, so the app initializes
    // while the splash is on screen.
    Window(
        onCloseRequest = ::exitApplication,
        title = "DosthMan",
        icon = icon,
        state = windowState,
        visible = !showSplash,
    ) {
        App()
    }

    if (showSplash) {
        Window(
            onCloseRequest = ::exitApplication,
            title = "DosthMan",
            icon = icon,
            state = rememberWindowState(
                position = WindowPosition.Aligned(Alignment.Center),
                size = DpSize(460.dp, 320.dp),
            ),
            undecorated = true,
            resizable = false,
            alwaysOnTop = true,
        ) {
            SplashScreen()
        }
    }
}
