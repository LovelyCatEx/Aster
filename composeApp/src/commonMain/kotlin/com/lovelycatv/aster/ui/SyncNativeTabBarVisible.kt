package com.lovelycatv.aster.ui

// 把底部导航是否显示的状态同步到平台原生导航，非原生导航平台为空实现
internal expect fun syncNativeTabBarVisible(visible: Boolean)
