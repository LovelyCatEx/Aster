package com.lovelycatv.aster.autofill

import android.os.Build

// 自动填充框架自 API 26 提供，启用与否由用户在系统设置中决定
internal actual fun isAutofillSupported(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
