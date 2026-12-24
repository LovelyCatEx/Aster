package com.lovelycatv.aster.ui

// 把底部栏样式推送给平台外壳，原生底部栏据此决定是否承载页面
internal expect fun syncNativeBottomBarStyle(style: String)
