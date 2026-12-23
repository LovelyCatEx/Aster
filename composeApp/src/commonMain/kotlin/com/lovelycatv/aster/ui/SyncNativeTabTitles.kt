package com.lovelycatv.aster.ui

// 把当前语言的底部导航标签同步到平台原生导航，非原生导航平台为空实现
internal expect fun syncNativeTabTitles(titles: List<String>)
