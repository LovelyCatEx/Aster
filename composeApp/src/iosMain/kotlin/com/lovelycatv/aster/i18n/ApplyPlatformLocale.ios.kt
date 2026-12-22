package com.lovelycatv.aster.i18n

import platform.Foundation.NSUserDefaults

// iOS 的界面语言由 AppleLanguages 决定，新值在下次启动时生效
internal actual fun applyPlatformLocale(localeTag: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(localeTag), forKey = "AppleLanguages")
}
