package com.lovelycatv.aster.ui

/**
 * iOS 原生底部导航的选中项桥接：Compose 侧横向滑动分页后通知 SwiftUI 切换选中的 tab。
 */
object IosTabSelection {
    // SwiftUI 注册的回调，接收需要选中的 tab 下标
    var onChange: ((Int) -> Unit)? = null

    internal fun update(index: Int) {
        onChange?.invoke(index)
    }
}
