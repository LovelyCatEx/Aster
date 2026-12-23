package com.lovelycatv.aster.util

import java.util.Locale

internal actual fun platformRegionCode(): String? =
    Locale.getDefault().country.uppercase().takeIf { it.isNotBlank() }
