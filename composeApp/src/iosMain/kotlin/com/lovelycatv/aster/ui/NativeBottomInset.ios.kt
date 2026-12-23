package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp

@Composable
internal actual fun rememberNativeBottomInset(): Dp = IosNativeInset.bottomInset
