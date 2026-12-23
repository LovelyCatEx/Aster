package com.lovelycatv.aster.util

import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.countryCode

internal actual fun platformRegionCode(): String? =
    NSLocale.currentLocale.countryCode?.uppercase()?.takeIf { it.isNotBlank() }
