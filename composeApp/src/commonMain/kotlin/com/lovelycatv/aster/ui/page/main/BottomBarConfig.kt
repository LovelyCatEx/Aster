package com.lovelycatv.aster.ui.page.main

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lovelycatv.aster.ui.isNativeTabBarSupported

/**
 * 主界面底部栏配置：底部栏样式与多余 tab 的收纳方式，两者都持久化到本机偏好。
 */
internal object BottomBarConfig {
    const val STYLE_PREFERENCE_KEY = "bottom_bar_style"
    const val TRAY_MODE_PREFERENCE_KEY = "bottom_bar_tray_mode"

    const val STYLE_DEFAULT = "default"
    const val STYLE_NATIVE = "native"
    const val TRAY_FLAT = "flat"
    const val TRAY_BOX = "box"

    val supportedStyles = listOf(STYLE_DEFAULT, STYLE_NATIVE)
    val supportedTrayModes = listOf(TRAY_FLAT, TRAY_BOX)

    // 未配置时的默认样式：提供原生底部栏的平台用原生样式，其余平台用默认样式
    private val defaultStyle = if (isNativeTabBarSupported()) STYLE_NATIVE else STYLE_DEFAULT

    // 当前底部栏样式
    var style: String by mutableStateOf(defaultStyle)
        private set

    // 当前收纳方式，原生底部栏固定五项，默认即收纳箱
    var trayMode: String by mutableStateOf(if (defaultStyle == STYLE_NATIVE) TRAY_BOX else TRAY_FLAT)
        private set

    // 平台原生底部栏只有 iOS 提供，其余平台只能选默认样式
    val nativeStyleAvailable: Boolean get() = isNativeTabBarSupported()

    // 平台原生底部栏固定展示五项，收纳方式随之锁定为收纳箱
    val trayModeLocked: Boolean get() = style == STYLE_NATIVE && nativeStyleAvailable

    // 实际生效的收纳方式，锁定状态下为收纳箱
    val effectiveTrayMode: String get() = if (trayModeLocked) TRAY_BOX else trayMode

    fun applyStyle(tag: String) {
        // 1. 未知取值与不可用的平台原生样式一律忽略
        if (tag !in supportedStyles) return
        if (tag == STYLE_NATIVE && !nativeStyleAvailable) return

        // 2. 平台原生底部栏固定展示五项，收纳方式随之落回收纳箱
        style = tag
        if (tag == STYLE_NATIVE) trayMode = TRAY_BOX
    }

    fun applyTrayMode(tag: String) {
        // 收纳方式被锁定时忽略不收纳的取值
        if (tag !in supportedTrayModes) return
        if (tag == TRAY_FLAT && trayModeLocked) return
        trayMode = tag
    }
}
