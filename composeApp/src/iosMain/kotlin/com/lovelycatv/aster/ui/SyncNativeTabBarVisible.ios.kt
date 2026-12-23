package com.lovelycatv.aster.ui

internal actual fun syncNativeTabBarVisible(visible: Boolean) {
    IosTabBar.update(visible)
}
