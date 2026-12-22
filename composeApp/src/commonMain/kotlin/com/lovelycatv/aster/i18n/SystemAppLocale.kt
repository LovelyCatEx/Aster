package com.lovelycatv.aster.i18n

import androidx.compose.ui.text.intl.Locale

internal fun systemAppLocale(): String =
    if (Locale.current.language.lowercase() == "zh") AppLocale.CHINESE_SIMPLIFIED else AppLocale.ENGLISH
