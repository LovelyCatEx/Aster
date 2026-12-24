package com.lovelycatv.aster.ui

// 平台原生底部栏能力：目前仅 iOS 提供，其余平台只能由 Compose 绘制底部栏
internal expect fun isNativeTabBarSupported(): Boolean
