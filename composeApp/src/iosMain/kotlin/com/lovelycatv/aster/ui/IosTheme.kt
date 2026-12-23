package com.lovelycatv.aster.ui

/**
 * iOS 原生外壳的主题状态：Compose 侧推送当前主题，SwiftUI 侧读取属性并显示。
 * 回调为无参闭包，参数以属性形式暴露，避免函数类型参数的装箱映射。
 */
object IosTheme {
    var isDark: Boolean = false
        private set
    var themeMode: String = "system"
        private set
    var primaryArgb: Long = 0xFF3A9FFFL
        private set
    var backgroundArgb: Long = 0xFFF8F9FFL
        private set

    // SwiftUI 注册的无参回调，赋值时立即回传当前状态，Compose 侧主题变化时再次触发
    var onChange: (() -> Unit)? = null
        set(value) {
            field = value
            value?.invoke()
        }

    internal fun update(newIsDark: Boolean, newThemeMode: String, newPrimaryArgb: Long, newBackgroundArgb: Long) {
        isDark = newIsDark
        themeMode = newThemeMode
        primaryArgb = newPrimaryArgb
        backgroundArgb = newBackgroundArgb
        onChange?.invoke()
    }
}
