package com.lovelycatv.aster.i18n

import java.util.Locale

// Android 的 LocaleList.getDefault() 以默认 Locale 为首项，修改默认 Locale 即可驱动 Compose 资源语言
internal actual fun applyPlatformLocale(localeTag: String) {
    Locale.setDefault(Locale.forLanguageTag(localeTag))
}
