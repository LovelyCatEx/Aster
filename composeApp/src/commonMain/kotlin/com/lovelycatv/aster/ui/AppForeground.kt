package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable

// 应用是否处于前台：Android/iOS 退到后台或桌面窗口失焦时为 false
@Composable
internal expect fun rememberAppForeground(): Boolean
