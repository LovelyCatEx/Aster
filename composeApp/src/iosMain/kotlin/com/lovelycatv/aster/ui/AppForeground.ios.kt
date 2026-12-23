package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import platform.Foundation.NSNotificationCenter

@Composable
internal actual fun rememberAppForeground(): Boolean {
    var foreground by remember { mutableStateOf(true) }
    DisposableEffect(Unit) {
        val center = NSNotificationCenter.defaultCenter
        val backgroundObserver = center.addObserverForName(
            name = "UIApplicationDidEnterBackgroundNotification",
            `object` = null,
            queue = null,
        ) { foreground = false }
        val foregroundObserver = center.addObserverForName(
            name = "UIApplicationWillEnterForegroundNotification",
            `object` = null,
            queue = null,
        ) { foreground = true }
        onDispose {
            center.removeObserver(backgroundObserver)
            center.removeObserver(foregroundObserver)
        }
    }
    return foreground
}
