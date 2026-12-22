package com.lovelycatv.aster

import androidx.compose.ui.window.ComposeUIViewController
import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.di.appModule
import org.koin.core.context.startKoin

fun MainViewController() = run {
    startKoin {
        modules(appModule(createAsterDatabase()))
    }
    ComposeUIViewController { App() }
}
