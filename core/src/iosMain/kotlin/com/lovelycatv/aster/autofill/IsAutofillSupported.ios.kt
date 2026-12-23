package com.lovelycatv.aster.autofill

import platform.Foundation.NSBundle
import platform.Foundation.NSFileManager

// 主应用包内嵌自动填充扩展时该能力才可用
actual fun isAutofillSupported(): Boolean {
    val pluginsPath = NSBundle.mainBundle.builtInPlugInsPath ?: return false
    return NSFileManager.defaultManager.fileExistsAtPath("$pluginsPath/AsterAutofill.appex")
}
