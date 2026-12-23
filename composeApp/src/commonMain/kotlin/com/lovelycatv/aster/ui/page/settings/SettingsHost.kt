package com.lovelycatv.aster.ui.page.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lovelycatv.aster.autofill.isAutofillSupported
import com.lovelycatv.aster.autofill.requestEnableAutofillService
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
internal fun SettingsHost(
    modifier: Modifier = Modifier,
) {
    val preferenceService: PreferenceService = koinInject()
    val vaultService: VaultService = koinInject()
    val itemService: ItemService = koinInject()
    val scope = rememberCoroutineScope()
    var itemCount by remember { mutableStateOf(0) }
    LaunchedEffect(vaultService, itemService) {
        val vault = vaultService.ensureDefaultVault(currentTimeMillis())
        itemService.observeItemDetails(vault.id).collect { details -> itemCount = details.size }
    }
    SettingsScreen(
        state = settingsUiState(
            itemCount = itemCount,
            languageTag = AppLocale.current,
            appearanceTag = AppThemeMode.current,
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
        onEnableAutofill = ::requestEnableAutofillService,
        modifier = modifier,
    )
}
