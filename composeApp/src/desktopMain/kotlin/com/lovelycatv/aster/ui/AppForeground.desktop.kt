package com.lovelycatv.aster.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalWindowInfo

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun rememberAppForeground(): Boolean = LocalWindowInfo.current.isWindowFocused
