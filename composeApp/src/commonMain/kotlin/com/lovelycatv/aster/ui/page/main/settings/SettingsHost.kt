package com.lovelycatv.aster.ui.page.main.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lovelycatv.aster.autofill.isAutofillSupported
import com.lovelycatv.aster.autofill.requestEnableAutofillService
import com.lovelycatv.aster.backup.BackupService
import com.lovelycatv.aster.backup.pickBackupFile
import com.lovelycatv.aster.backup.saveBackupFile
import com.lovelycatv.aster.db.service.BiometricStatus
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.PreferenceService
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.ui.page.main.BottomBarConfig
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Composable
internal fun SettingsHost(
    vaultId: Long,
    vaultName: String,
    itemCount: Int,
    onManageVaults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val preferenceService: PreferenceService = koinInject()
    val backupService: BackupService = koinInject()
    val scope = rememberCoroutineScope()
    val vaultService: VaultService = koinInject()
    var biometric by remember(vaultId) { mutableStateOf<BiometricStatus?>(null) }
    var busy by remember(vaultId) { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(vaultId, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (!busy) biometric = vaultService.biometricStatus(vaultId)
        }
    }
    SettingsScreen(
        biometric = biometric,
        biometricBusy = busy,
        onBiometricChange = { enabled ->
            if (!busy) {
                busy = true
                scope.launch {
                    try {
                        biometric = vaultService.setBiometricUnlock(vaultId, enabled, currentTimeMillis())
                    } finally {
                        busy = false
                    }
                }
            }
        },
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
        onSelectBottomBarStyle = { tag ->
            scope.launch {
                BottomBarConfig.applyStyle(tag)
                // 样式与收纳方式可能被同时改写，一并写入数据库
                preferenceService.putString(BottomBarConfig.STYLE_PREFERENCE_KEY, BottomBarConfig.style)
                preferenceService.putString(
                    BottomBarConfig.TRAY_MODE_PREFERENCE_KEY,
                    BottomBarConfig.trayMode,
                )
            }
        },
        onSelectTrayMode = { tag ->
            scope.launch {
                BottomBarConfig.applyTrayMode(tag)
                preferenceService.putString(BottomBarConfig.TRAY_MODE_PREFERENCE_KEY, BottomBarConfig.trayMode)
            }
        },
        onEnableAutofill = ::requestEnableAutofillService,
        onManageVaults = onManageVaults,
        onExportBackup = {
            val now = currentTimeMillis()
            val content = backupService.exportVault(vaultId, now)
            if (content == null) null else saveBackupFile(backupFileName(now), content)
        },
        onPickBackup = { pickBackupFile() },
        onImportBackup = { content ->
            backupService.importBackup(content, currentTimeMillis())
        },
        modifier = modifier,
    )
}

// 备份文件名携带导出时刻，避免多次导出相互覆盖
private fun backupFileName(now: Long): String = "aster-backup-$now.asterbackup"
