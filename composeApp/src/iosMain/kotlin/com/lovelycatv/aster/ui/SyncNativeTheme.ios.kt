package com.lovelycatv.aster.ui

internal actual fun syncNativeTheme(
    isDark: Boolean,
    themeMode: String,
    primaryArgb: Long,
    backgroundArgb: Long,
) {
    IosTheme.update(isDark, themeMode, primaryArgb, backgroundArgb)
}
