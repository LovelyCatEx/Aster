package com.lovelycatv.aster.ui

/**
 * iOS 原生底部导航的显示状态桥接：Compose 侧按当前页面推送是否显示导航，SwiftUI 侧读取属性。
 * 回调为无参闭包，参数以属性形式暴露，避免函数类型参数的装箱映射。
 */
object IosTabBar {
    // 底部导航当前是否需要显示，未解锁前的引导页与解锁页为 false
    var visible: Boolean = false
        private set

    // SwiftUI 注册的无参回调，赋值时立即回传当前状态
    var onChange: (() -> Unit)? = null
        set(value) {
            field = value
            value?.invoke()
        }

    internal fun update(newVisible: Boolean) {
        if (visible == newVisible) return
        visible = newVisible
        onChange?.invoke()
    }
}
