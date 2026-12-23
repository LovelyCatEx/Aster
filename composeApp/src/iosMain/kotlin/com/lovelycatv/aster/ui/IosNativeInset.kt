package com.lovelycatv.aster.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iOS 原生底部导航占用高度的桥接：SwiftUI 侧测量后推送，Compose 侧据此留出避让空间。
 */
object IosNativeInset {
    // 原生底部导航占用的高度，单位为 pt，与 Compose 的 dp 一一对应
    internal var bottomInset: Dp by mutableStateOf(0.dp)
        private set

    fun updateBottomInset(bottom: Double) {
        bottomInset = bottom.coerceAtLeast(0.0).dp
    }
}
