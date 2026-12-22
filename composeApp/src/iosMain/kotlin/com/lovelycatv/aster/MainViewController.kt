package com.lovelycatv.aster

import androidx.compose.ui.window.ComposeUIViewController
import com.lovelycatv.aster.db.createAsterDatabase

private val database by lazy { createAsterDatabase() }

fun MainViewController() = ComposeUIViewController { App(database) }
