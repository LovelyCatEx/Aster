package com.lovelycatv.aster

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.di.appModule
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(appModule(createAsterDatabase()))
    }
    application {
        val state = rememberWindowState()

        state.size = DpSize(540.dp, 960.dp)
        state.position = WindowPosition(Alignment.Center)
        state.isMinimized = false

        Window(
            onCloseRequest = ::exitApplication,
            title = "Aster",
            state = state
        ) {
            App()
        }
    }
}
