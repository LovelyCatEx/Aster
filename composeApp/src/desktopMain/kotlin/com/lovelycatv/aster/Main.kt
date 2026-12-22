package com.lovelycatv.aster

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.lovelycatv.aster.db.createAsterDatabase

fun main() = application {
    val database = createAsterDatabase()
    val state = rememberWindowState()

    state.size = DpSize(540.dp, 960.dp)

    Window(
        onCloseRequest = ::exitApplication,
        title = "Aster",
        state = state
    ) {
        App(database)
    }
}
