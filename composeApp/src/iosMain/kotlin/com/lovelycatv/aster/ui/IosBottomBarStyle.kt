package com.lovelycatv.aster.ui

/**
 * iOS 底部栏样式桥接：Compose 侧推送当前样式，SwiftUI 侧据此外挂原生 TabView 或单个 Compose 容器。
 */
object IosBottomBarStyle {
    // 底部栏样式标识，与 BottomBarConfig 的样式取值一致，默认与 iOS 的默认样式一致
    var style: String = "native"
        private set

    // SwiftUI 注册的无参回调，赋值时立即回传当前样式
    var onChange: (() -> Unit)? = null
        set(value) {
            field = value
            value?.invoke()
        }

    internal fun update(newStyle: String) {
        if (style == newStyle) return
        style = newStyle
        onChange?.invoke()
    }
}
