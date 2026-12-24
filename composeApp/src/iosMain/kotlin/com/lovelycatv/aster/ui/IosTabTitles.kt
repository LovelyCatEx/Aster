package com.lovelycatv.aster.ui

/**
 * iOS 原生底部导航的标签文案桥接：Compose 侧按当前语言推送标签，SwiftUI 侧注册回调接收。
 */
object IosTabTitles {
    private var currentTitles: List<String> = listOf(
        "Vault",
        "Favorites",
        "Authenticator",
        "Cards",
        "Notes",
        "Generator",
        "Settings",
    )

    // SwiftUI 注册的回调，赋值时立即回传当前标签
    var onChange: ((List<String>) -> Unit)? = null
        set(value) {
            field = value
            value?.invoke(currentTitles)
        }

    internal fun update(titles: List<String>) {
        if (titles == currentTitles) return
        currentTitles = titles
        onChange?.invoke(titles)
    }
}
