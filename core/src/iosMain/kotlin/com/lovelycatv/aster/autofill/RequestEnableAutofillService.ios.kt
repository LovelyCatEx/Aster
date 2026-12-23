package com.lovelycatv.aster.autofill

import platform.Foundation.NSURL
import platform.UIKit.*

// iOS 无直接开启自动填充扩展的系统设置页，跳转至本应用设置页由用户手动开启
actual fun requestEnableAutofillService() {
    val url = NSURL(string = UIApplicationOpenSettingsURLString)
    UIApplication.sharedApplication.openURL(
        url = url,
        options = emptyMap<Any?, Any>(),
        completionHandler = null,
    )
}
