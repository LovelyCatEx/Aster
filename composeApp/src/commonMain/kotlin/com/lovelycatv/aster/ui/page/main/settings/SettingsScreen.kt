package com.lovelycatv.aster.ui.page.main.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.backup.BackupImportResult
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
import com.lovelycatv.aster.ui.component.icon.FilterIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.security.AutoLockTimeout
import com.lovelycatv.aster.ui.theme.AppThemeMode
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource


@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
    onSelectLanguage: (String) -> Unit = {},
    onSelectAppearance: (String) -> Unit = {},
    onSelectAutoLock: (String) -> Unit = {},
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
            ProfileCard(state = state)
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
private fun ProfileCard(state: SettingsUiState) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainer),
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(text = state.profileName) },
            supportingContent = { Text(text = state.profileEmail) },
            leadingContent = {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        NavVaultIcon(iconSize = 24.dp, tint = colors.onPrimaryContainer)
                    }
                }
            },
            trailingContent = {
                ChevronRightIcon(iconSize = 24.dp, tint = colors.onSurfaceVariant)
            },
        )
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
        BackupImportResult.UnsupportedVersion -> stringResource(Res.string.backup_import_unsupported_version)
        BackupImportResult.EmptyBackup -> stringResource(Res.string.backup_import_empty)
        is BackupImportResult.Success -> ""
    }
}
