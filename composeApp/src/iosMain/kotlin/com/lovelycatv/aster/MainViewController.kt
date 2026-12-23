package com.lovelycatv.aster

import androidx.compose.ui.window.ComposeUIViewController
import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.di.appModule
import org.koin.core.context.startKoin
import org.koin.mp.KoinPlatformTools
import platform.UIKit.*

fun MainViewController(tabIndex: Int): UIViewController {
    // 每个 tab 各持一个界面控制器，Koin 仅在首个控制器启动
    if (KoinPlatformTools.defaultContext().getOrNull() == null) {
        startKoin {
            modules(appModule(createAsterDatabase()))
        }
    }
    return ComposeUIViewController { App(fixedTabIndex = tabIndex) }
}
