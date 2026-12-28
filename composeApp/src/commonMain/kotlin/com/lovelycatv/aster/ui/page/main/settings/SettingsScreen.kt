package com.lovelycatv.aster.ui.page.main.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.backup.BackupImportResult
import com.lovelycatv.aster.db.service.BiometricStatus
import com.lovelycatv.aster.i18n.AppLocale
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.backup_export_failed
import com.lovelycatv.aster.resources.backup_export_success
import com.lovelycatv.aster.resources.backup_export_title
import com.lovelycatv.aster.resources.backup_import_empty
import com.lovelycatv.aster.resources.backup_import_invalid_file
import com.lovelycatv.aster.resources.backup_import_success
import com.lovelycatv.aster.resources.backup_import_title
import com.lovelycatv.aster.resources.backup_import_unsupported_version
import com.lovelycatv.aster.resources.settings_appearance
import com.lovelycatv.aster.resources.settings_appearance_dark
import com.lovelycatv.aster.resources.settings_appearance_dialog_subtitle
import com.lovelycatv.aster.resources.settings_appearance_light
import com.lovelycatv.aster.resources.settings_appearance_system
import com.lovelycatv.aster.resources.settings_auto_lock
import com.lovelycatv.aster.resources.settings_auto_lock_dialog_subtitle
import com.lovelycatv.aster.resources.auto_lock_15m
import com.lovelycatv.aster.resources.auto_lock_1m
import com.lovelycatv.aster.resources.auto_lock_5m
import com.lovelycatv.aster.resources.auto_lock_immediate
import com.lovelycatv.aster.resources.auto_lock_never
import com.lovelycatv.aster.resources.settings_autofill
import com.lovelycatv.aster.resources.settings_autofill_open_settings
import com.lovelycatv.aster.resources.settings_autofill_unsupported
import com.lovelycatv.aster.resources.settings_backup_export
import com.lovelycatv.aster.resources.settings_backup_import
import com.lovelycatv.aster.resources.settings_backup_sync
import com.lovelycatv.aster.resources.settings_backup_up_to_date
import com.lovelycatv.aster.resources.settings_biometric
import com.lovelycatv.aster.resources.settings_biometric_auth_failed
import com.lovelycatv.aster.resources.settings_biometric_delete_failed
import com.lovelycatv.aster.resources.settings_biometric_save_failed
import com.lovelycatv.aster.resources.settings_biometric_unavailable
import com.lovelycatv.aster.resources.settings_vault
import com.lovelycatv.aster.resources.settings_bottom_bar
import com.lovelycatv.aster.resources.settings_bottom_bar_style_default
import com.lovelycatv.aster.resources.settings_bottom_bar_style_native
import com.lovelycatv.aster.resources.settings_bottom_bar_style_native_unavailable
import com.lovelycatv.aster.resources.settings_bottom_bar_tray
import com.lovelycatv.aster.resources.settings_bottom_bar_tray_box
import com.lovelycatv.aster.resources.settings_bottom_bar_tray_flat
import com.lovelycatv.aster.resources.settings_bottom_bar_tray_locked
import com.lovelycatv.aster.resources.settings_coming_soon_message
import com.lovelycatv.aster.resources.settings_coming_soon_title
import com.lovelycatv.aster.resources.settings_dialog_cancel
import com.lovelycatv.aster.resources.settings_dialog_confirm
import com.lovelycatv.aster.resources.settings_help_support
import com.lovelycatv.aster.resources.settings_language
import com.lovelycatv.aster.resources.settings_language_cancel
import com.lovelycatv.aster.resources.settings_language_chinese
import com.lovelycatv.aster.resources.settings_language_confirm
import com.lovelycatv.aster.resources.settings_language_dialog_subtitle
import com.lovelycatv.aster.resources.settings_language_english
import com.lovelycatv.aster.resources.settings_personal_vault_items
import com.lovelycatv.aster.resources.settings_preferences
import com.lovelycatv.aster.resources.settings_privacy_policy
import com.lovelycatv.aster.resources.settings_version_note
import com.lovelycatv.aster.resources.settings_your_data
import com.lovelycatv.aster.ui.component.AsterDialogOption
import com.lovelycatv.aster.ui.component.AsterMessageDialog
import com.lovelycatv.aster.ui.component.AsterOptionDialog
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.DragHandleIcon
import com.lovelycatv.aster.ui.component.icon.FilterIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.page.main.BottomBarConfig
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource


@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
    biometric: BiometricStatus? = null,
    biometricBusy: Boolean = false,
    onBiometricChange: (Boolean) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    onSelectAppearance: (String) -> Unit = {},
    onSelectAutoLock: (String) -> Unit = {},
    onSelectBottomBarStyle: (String) -> Unit = {},
    onSelectTrayMode: (String) -> Unit = {},
    onEnableAutofill: () -> Unit = {},
    onManageVaults: () -> Unit = {},
    onExportBackup: suspend () -> String? = { null },
    onPickBackup: suspend () -> String? = { null },
    onImportBackup: suspend (String) -> BackupImportResult = { BackupImportResult.InvalidFile },
) {
    val scope = rememberCoroutineScope()
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showAutoLockDialog by remember { mutableStateOf(false) }
    var showBottomBarSheet by remember { mutableStateOf(false) }
    var showComingSoonDialog by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<BackupNotice?>(null) }
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SettingsSection(title = stringResource(Res.string.settings_preferences)) {
                SettingsRow(
                    icon = { FilterIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_appearance),
                    value = appearanceLabel(state.appearanceTag),
                    onClick = { showAppearanceDialog = true },
                )
                SettingsRow(
                    icon = { ClockIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_auto_lock),
                    value = autoLockLabel(state.autoLockTag),
                    onClick = { showAutoLockDialog = true },
                )
                SettingsRow(
                    icon = { DragHandleIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_bottom_bar),
                    value = "${bottomBarStyleLabel(state.bottomBarStyleTag)} · ${trayModeLabel(state.trayModeTag)}",
                    onClick = { showBottomBarSheet = true },
                )
                SettingsRow(
                    icon = { DocumentIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_language),
                    value = languageLabel(state.languageTag),
                    onClick = { showLanguageDialog = true },
                )
                SettingsRow(
                    icon = { KeyIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_autofill),
                    value = stringResource(
                        if (state.autofillSupported) {
                            Res.string.settings_autofill_open_settings
                        } else {
                            Res.string.settings_autofill_unsupported
                        },
                    ),
                    onClick = if (state.autofillSupported) onEnableAutofill else ({}),
                )
            }
            if (biometric != null) {
                SettingsSection(title = stringResource(Res.string.settings_vault)) {
                    val checked = biometric == BiometricStatus.ENABLED || biometric == BiometricStatus.DELETE_FAILED
                    val available = !biometricBusy && biometric != BiometricStatus.UNAVAILABLE
                    val message = when (biometric) {
                        BiometricStatus.UNAVAILABLE -> Res.string.settings_biometric_unavailable
                        BiometricStatus.AUTHENTICATION_FAILED -> Res.string.settings_biometric_auth_failed
                        BiometricStatus.SAVE_FAILED -> Res.string.settings_biometric_save_failed
                        BiometricStatus.DELETE_FAILED -> Res.string.settings_biometric_delete_failed
                        BiometricStatus.ENABLED, BiometricStatus.DISABLED -> null
                    }
                    ListItem(
                        modifier = Modifier.toggleable(
                            value = checked,
                            enabled = available,
                            role = Role.Switch,
                            onValueChange = onBiometricChange,
                        ),
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        leadingContent = { ShieldIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                        headlineContent = { Text(stringResource(Res.string.settings_biometric)) },
                        supportingContent = if (message == null) null else {
                            {
                                Text(
                                    text = stringResource(message),
                                    color = if (biometric == BiometricStatus.UNAVAILABLE) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else MaterialTheme.colorScheme.error,
                                )
                            }
                        },
                        trailingContent = { Switch(checked = checked, enabled = available, onCheckedChange = null) },
                    )
                }
            }
            SettingsSection(title = stringResource(Res.string.settings_your_data)) {
                SettingsRow(
                    icon = { NavVaultIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = state.vaultName,
                    value = stringResource(Res.string.settings_personal_vault_items, state.itemCount),
                    onClick = onManageVaults,
                )
                SettingsRow(
                    icon = { DocumentIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_backup_export),
                    onClick = {
                        scope.launch {
                            val fileName = onExportBackup()
                            notice = if (fileName == null) BackupNotice.ExportFailed else BackupNotice.Exported(fileName)
                        }
                    },
                )
                SettingsRow(
                    icon = { DocumentIcon(iconSize = 24.dp, tint = LocalContentColor.current) },
                    label = stringResource(Res.string.settings_backup_import),
                    onClick = {
                        scope.launch {
                            val content = onPickBackup() ?: return@launch
                            val result = onImportBackup(content)
                            notice = when (result) {
                                is BackupImportResult.Success ->
                                    BackupNotice.Imported(result.vaultNames.size, result.itemCount)

                                else -> BackupNotice.ImportFailed(result)
                            }
                        }
                    },
                )
                SettingsRow(
                    icon = { ShieldIcon(iconSize = 24.dp, tint = LocalContentColor.current, checked = true) },
                    label = stringResource(Res.string.settings_backup_sync),
                    value = stringResource(Res.string.settings_backup_up_to_date),
                    onClick = { showComingSoonDialog = true },
                )
            }
            SettingsFooter()
        }
        if (showAppearanceDialog) {
            AppearanceDialog(
                selectedTag = state.appearanceTag,
                onDismiss = { showAppearanceDialog = false },
                onSelect = { tag ->
                    showAppearanceDialog = false
                    onSelectAppearance(tag)
                },
            )
        }
        if (showLanguageDialog) {
            LanguageDialog(
                selectedTag = state.languageTag,
                onDismiss = { showLanguageDialog = false },
                onSelect = { tag ->
                    showLanguageDialog = false
                    onSelectLanguage(tag)
                },
            )
        }
        if (showAutoLockDialog) {
            AutoLockDialog(
                selectedTag = state.autoLockTag,
                onDismiss = { showAutoLockDialog = false },
                onSelect = { tag ->
                    showAutoLockDialog = false
                    onSelectAutoLock(tag)
                },
            )
        }
        if (showBottomBarSheet) {
            BottomBarSheet(
                state = state,
                onSelectStyle = onSelectBottomBarStyle,
                onSelectTrayMode = onSelectTrayMode,
                onDismiss = { showBottomBarSheet = false },
            )
        }
        if (showComingSoonDialog) {
            AsterMessageDialog(
                title = stringResource(Res.string.settings_coming_soon_title),
                message = stringResource(Res.string.settings_coming_soon_message),
                confirmLabel = stringResource(Res.string.settings_dialog_confirm),
                onConfirm = { showComingSoonDialog = false },
            )
        }
        notice?.let { current ->
            AsterMessageDialog(
                title = backupNoticeTitle(current),
                message = backupNoticeMessage(current),
                confirmLabel = stringResource(Res.string.settings_dialog_confirm),
                onConfirm = { notice = null },
            )
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
        ) {
            Column(content = { content() })
        }
    }
}

@Composable
private fun SettingsRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String? = null,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { icon() },
        headlineContent = { Text(text = label) },
        supportingContent = if (value != null) {
            { Text(text = value) }
        } else {
            null
        },
        trailingContent = {
            ChevronRightIcon(iconSize = 24.dp, tint = colors.onSurfaceVariant)
        },
    )
}

@Composable
private fun SettingsFooter() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_help_support),
                style = typography.bodyMedium,
            )
            Text(
                text = "·",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.settings_privacy_policy),
                style = typography.bodyMedium,
            )
        }
        Text(
            text = stringResource(Res.string.settings_version_note),
            style = typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun AppearanceDialog(
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var pendingTag by remember { mutableStateOf(selectedTag) }
    AsterOptionDialog(
        title = stringResource(Res.string.settings_appearance),
        description = stringResource(Res.string.settings_appearance_dialog_subtitle),
        options = AppThemeMode.supportedTags.map { tag ->
            AsterDialogOption(key = tag, label = appearanceLabel(tag), selected = tag == pendingTag)
        },
        onOptionClick = { pendingTag = it },
        onDismiss = onDismiss,
        confirmLabel = stringResource(Res.string.settings_dialog_confirm),
        onConfirm = { onSelect(pendingTag) },
        dismissLabel = stringResource(Res.string.settings_dialog_cancel),
    )
}

@Composable
private fun LanguageDialog(
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var pendingTag by remember { mutableStateOf(selectedTag) }
    AsterOptionDialog(
        title = stringResource(Res.string.settings_language),
        description = stringResource(Res.string.settings_language_dialog_subtitle),
        options = AppLocale.supportedTags.map { tag ->
            AsterDialogOption(key = tag, label = languageLabel(tag), selected = tag == pendingTag)
        },
        onOptionClick = { pendingTag = it },
        onDismiss = onDismiss,
        confirmLabel = stringResource(Res.string.settings_language_confirm),
        onConfirm = { onSelect(pendingTag) },
        dismissLabel = stringResource(Res.string.settings_language_cancel),
    )
}

@Composable
private fun AutoLockDialog(
    selectedTag: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    var pendingTag by remember { mutableStateOf(selectedTag) }
    AsterOptionDialog(
        title = stringResource(Res.string.settings_auto_lock),
        description = stringResource(Res.string.settings_auto_lock_dialog_subtitle),
        options = AutoLockTimeout.supportedTags.map { tag ->
            AsterDialogOption(key = tag, label = autoLockLabel(tag), selected = tag == pendingTag)
        },
        onOptionClick = { pendingTag = it },
        onDismiss = onDismiss,
        confirmLabel = stringResource(Res.string.settings_dialog_confirm),
        onConfirm = { onSelect(pendingTag) },
        dismissLabel = stringResource(Res.string.settings_dialog_cancel),
    )
}

// 底部栏设置面板：样式与收纳方式各自单选，改动即时生效
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomBarSheet(
    state: SettingsUiState,
    onSelectStyle: (String) -> Unit,
    onSelectTrayMode: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings_bottom_bar),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            )
            BottomBarRadioRow(
                label = stringResource(Res.string.settings_bottom_bar_style_default),
                selected = state.bottomBarStyleTag == BottomBarConfig.STYLE_DEFAULT,
                onClick = { onSelectStyle(BottomBarConfig.STYLE_DEFAULT) },
            )
            BottomBarRadioRow(
                label = stringResource(Res.string.settings_bottom_bar_style_native),
                supporting = if (state.nativeBarAvailable) {
                    null
                } else {
                    stringResource(Res.string.settings_bottom_bar_style_native_unavailable)
                },
                selected = state.bottomBarStyleTag == BottomBarConfig.STYLE_NATIVE,
                enabled = state.nativeBarAvailable,
                onClick = { onSelectStyle(BottomBarConfig.STYLE_NATIVE) },
            )
            Text(
                text = stringResource(Res.string.settings_bottom_bar_tray),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
            )
            BottomBarRadioRow(
                label = stringResource(Res.string.settings_bottom_bar_tray_flat),
                supporting = if (state.trayModeLocked) {
                    stringResource(Res.string.settings_bottom_bar_tray_locked)
                } else {
                    null
                },
                selected = state.trayModeTag == BottomBarConfig.TRAY_FLAT,
                enabled = !state.trayModeLocked,
                onClick = { onSelectTrayMode(BottomBarConfig.TRAY_FLAT) },
            )
            BottomBarRadioRow(
                label = stringResource(Res.string.settings_bottom_bar_tray_box),
                selected = state.trayModeTag == BottomBarConfig.TRAY_BOX,
                enabled = !state.trayModeLocked,
                onClick = { onSelectTrayMode(BottomBarConfig.TRAY_BOX) },
            )
        }
    }
}

@Composable
private fun BottomBarRadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    supporting: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        modifier = Modifier.selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onClick,
        ),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = if (enabled) colors.onSurface else colors.onSurfaceVariant,
            supportingColor = colors.onSurfaceVariant,
        ),
        leadingContent = {
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        },
        headlineContent = { Text(text = label) },
        supportingContent = if (supporting != null) {
            { Text(text = supporting) }
        } else {
            null
        },
    )
}

@Composable
private fun bottomBarStyleLabel(tag: String): String = when (tag) {
    BottomBarConfig.STYLE_NATIVE -> stringResource(Res.string.settings_bottom_bar_style_native)
    else -> stringResource(Res.string.settings_bottom_bar_style_default)
}

@Composable
private fun trayModeLabel(tag: String): String = when (tag) {
    BottomBarConfig.TRAY_BOX -> stringResource(Res.string.settings_bottom_bar_tray_box)
    else -> stringResource(Res.string.settings_bottom_bar_tray_flat)
}

@Composable
private fun appearanceLabel(tag: String): String = when (tag) {
    AppThemeMode.LIGHT -> stringResource(Res.string.settings_appearance_light)
    AppThemeMode.DARK -> stringResource(Res.string.settings_appearance_dark)
    else -> stringResource(Res.string.settings_appearance_system)
}

@Composable
private fun autoLockLabel(tag: String): String = when (tag) {
    AutoLockTimeout.IMMEDIATE -> stringResource(Res.string.auto_lock_immediate)
    AutoLockTimeout.ONE_MINUTE -> stringResource(Res.string.auto_lock_1m)
    AutoLockTimeout.FIVE_MINUTES -> stringResource(Res.string.auto_lock_5m)
    AutoLockTimeout.FIFTEEN_MINUTES -> stringResource(Res.string.auto_lock_15m)
    else -> stringResource(Res.string.auto_lock_never)
}

@Composable
private fun languageLabel(tag: String): String = when (tag) {
    AppLocale.CHINESE_SIMPLIFIED -> stringResource(Res.string.settings_language_chinese)
    else -> stringResource(Res.string.settings_language_english)
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    AsterTheme {
        SettingsScreen(
            state = previewSettingsState,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

// 数据区的备份提示，导出与导入各自对应一条文案
private sealed interface BackupNotice {
    // 导出成功，携带保存后的文件名
    data class Exported(val fileName: String) : BackupNotice

    // 导入成功，携带新建库数量与条目总数
    data class Imported(val vaultCount: Int, val itemCount: Int) : BackupNotice

    // 导出失败
    data object ExportFailed : BackupNotice

    // 导入失败，携带服务返回的原因
    data class ImportFailed(val result: BackupImportResult) : BackupNotice
}

@Composable
private fun backupNoticeTitle(notice: BackupNotice): String = when (notice) {
    is BackupNotice.Imported, is BackupNotice.ImportFailed -> stringResource(Res.string.backup_import_title)
    else -> stringResource(Res.string.backup_export_title)
}

@Composable
private fun backupNoticeMessage(notice: BackupNotice): String = when (notice) {
    is BackupNotice.Exported -> stringResource(Res.string.backup_export_success, notice.fileName)
    BackupNotice.ExportFailed -> stringResource(Res.string.backup_export_failed)
    is BackupNotice.Imported -> stringResource(Res.string.backup_import_success, notice.itemCount, notice.vaultCount)
    is BackupNotice.ImportFailed -> when (notice.result) {
        BackupImportResult.InvalidFile -> stringResource(Res.string.backup_import_invalid_file)
        BackupImportResult.EmptyBackup -> stringResource(Res.string.backup_import_empty)
        is BackupImportResult.Success -> ""
    }
}
