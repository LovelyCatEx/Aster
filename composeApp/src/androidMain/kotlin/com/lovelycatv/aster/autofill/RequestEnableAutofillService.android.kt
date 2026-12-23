package com.lovelycatv.aster.autofill

import android.content.Intent
import android.os.Build
import android.provider.Settings

// 自动填充框架自 API 26 提供，低版本无系统设置页可跳转
internal actual fun requestEnableAutofillService() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val context = AndroidAutofillContext.applicationContext ?: return
    val intent = Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
