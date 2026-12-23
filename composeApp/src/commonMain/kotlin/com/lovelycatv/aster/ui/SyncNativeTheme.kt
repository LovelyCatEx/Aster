package com.lovelycatv.aster.ui

// 把当前主题的明暗、模式与关键颜色同步给平台原生外壳，非原生外壳平台为空实现
internal expect fun syncNativeTheme(
    isDark: Boolean,
    themeMode: String,
    primaryArgb: Long,
    backgroundArgb: Long,
)
