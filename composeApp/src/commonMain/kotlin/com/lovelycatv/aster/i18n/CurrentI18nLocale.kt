package com.lovelycatv.aster.i18n

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.intl.Locale

@Composable
internal fun currentI18nLocale(): String = Locale.current.toLanguageTag().lowercase()
