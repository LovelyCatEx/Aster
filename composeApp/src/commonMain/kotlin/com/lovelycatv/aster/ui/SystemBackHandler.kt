package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable

// 拦截系统返回事件，仅支持返回键与返回手势的平台生效
@Composable
internal expect fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit)
