package com.lovelycatv.aster.ui.page.main.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.lovelycatv.aster.autofill.isAutofillSupported
import com.lovelycatv.aster.autofill.requestEnableAutofillService
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.theme.AppThemeMode
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
internal fun SettingsHost(
    vaultName: String,
    itemCount: Int,
    onManageVaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preferenceService: PreferenceService = koinInject()
    val scope = rememberCoroutineScope()
    SettingsScreen(
        state = settingsUiState(
            vaultName = vaultName,
            itemCount = itemCount,
            languageTag = AppLocale.current,
            appearanceTag = AppThemeMode.current,
            autoLockTag = AutoLockTimeout.current,
            autofillSupported = isAutofillSupported(),
        ),
        onSelectLanguage = { tag ->
            scope.launch {
                // 语言切换会重建本页面所在的界面子树并取消当前作用域，写入须先于切换
                preferenceService.putString(AppLocale.PREFERENCE_KEY, tag)
                AppLocale.apply(tag)
            }
        },
        onSelectAppearance = { tag ->
            scope.launch {
                preferenceService.putString(AppThemeMode.PREFERENCE_KEY, tag)
                AppThemeMode.apply(tag)
            }
        },
        onSelectAutoLock = { tag ->
            scope.launch {
                preferenceService.putString(AutoLockTimeout.PREFERENCE_KEY, tag)
                AutoLockTimeout.apply(tag)
            }
        },
        onEnableAutofill = ::requestEnableAutofillService,
        onManageVaults = onManageVaults,
        modifier = modifier,
    )
}
