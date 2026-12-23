package com.lovelycatv.aster.ui

// 把 Compose 分页滑动后的选中下标通知给平台原生底部导航，非原生导航平台为空实现
internal expect fun notifyNativeTabSelected(index: Int)
