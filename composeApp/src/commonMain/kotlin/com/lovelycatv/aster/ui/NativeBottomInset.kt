package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

// 原生底部导航占用的高度，Compose 根布局按此避让；非原生导航平台为 0
@Composable
internal expect fun rememberNativeBottomInset(): Dp
