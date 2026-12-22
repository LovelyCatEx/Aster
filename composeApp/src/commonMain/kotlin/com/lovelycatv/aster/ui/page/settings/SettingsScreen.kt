package com.lovelycatv.aster.ui.page.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.settings_appearance
import com.lovelycatv.aster.resources.settings_appearance_system
import com.lovelycatv.aster.resources.settings_autofill
import com.lovelycatv.aster.resources.settings_autofill_enabled
import com.lovelycatv.aster.resources.settings_backup_sync
import com.lovelycatv.aster.resources.settings_backup_up_to_date
import com.lovelycatv.aster.resources.settings_clear_clipboard
import com.lovelycatv.aster.resources.settings_clear_clipboard_30_seconds
import com.lovelycatv.aster.resources.settings_help_support
import com.lovelycatv.aster.resources.settings_import_export
import com.lovelycatv.aster.resources.settings_language
import com.lovelycatv.aster.resources.settings_language_english
import com.lovelycatv.aster.resources.settings_personal_vault
import com.lovelycatv.aster.resources.settings_personal_vault_items
import com.lovelycatv.aster.resources.settings_preferences
import com.lovelycatv.aster.resources.settings_privacy_policy
import com.lovelycatv.aster.resources.settings_version_note
import com.lovelycatv.aster.resources.settings_your_data
import com.lovelycatv.aster.resources.vault_home_personal_space
import com.lovelycatv.aster.resources.vault_tab_settings
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.FilterIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsScreen(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AsterSpacing.lg),
    ) {
        SettingsHeader()
        ProfileCard(state = state)
        SettingsSection(title = stringResource(Res.string.settings_preferences)) {
            SettingsRow(
                icon = { tint -> FilterIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_appearance),
                value = stringResource(Res.string.settings_appearance_system),
            )
            SettingsRow(
                icon = { tint -> DocumentIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_language),
                value = stringResource(Res.string.settings_language_english),
            )
            SettingsRow(
                icon = { tint -> KeyIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_autofill),
                value = stringResource(Res.string.settings_autofill_enabled),
            )
            SettingsRow(
                icon = { tint -> CopyIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_clear_clipboard),
                value = stringResource(Res.string.settings_clear_clipboard_30_seconds),
            )
        }
        SettingsSection(title = stringResource(Res.string.settings_your_data)) {
            SettingsRow(
                icon = { tint -> NavVaultIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_personal_vault),
                value = stringResource(Res.string.settings_personal_vault_items, state.itemCount),
            )
            SettingsRow(
                icon = { tint -> DocumentIcon(iconSize = AsterSizes.md, tint = tint) },
                label = stringResource(Res.string.settings_import_export),
            )
            SettingsRow(
                icon = { tint -> ShieldIcon(iconSize = AsterSizes.md, tint = tint, checked = true) },
                label = stringResource(Res.string.settings_backup_sync),
                value = stringResource(Res.string.settings_backup_up_to_date),
            )
        }
        SettingsFooter()
        Spacer(modifier = Modifier.height(AsterSpacing.xl))
    }
}

@Composable
private fun SettingsHeader() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AsterSpacing.md, bottom = AsterSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
    ) {
        Text(
            text = stringResource(Res.string.vault_home_personal_space),
            style = typography.labelSmall.copy(
                fontWeight = AsterFontWeight.semiBold,
                letterSpacing = AsterLetterSpacing.wide,
            ),
            color = colors.onSurfaceVariant,
        )
        Text(
            text = stringResource(Res.string.vault_tab_settings),
            style = typography.headlineLarge,
            color = colors.onBackground,
        )
    }
}

@Composable
private fun ProfileCard(state: SettingsUiState) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        onClick = {},
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AsterSpacing.lg),
        shape = RoundedCornerShape(AsterRadius.lg),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AsterSpacing.md,
                    end = AsterSpacing.lg,
                    top = AsterSpacing.lg,
                    bottom = AsterSpacing.lg,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(AsterRadius.lg))
                    .background(colors.primary),
                contentAlignment = Alignment.Center,
            ) {
                NavVaultIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
            ) {
                Text(
                    text = state.profileName,
                    style = typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = state.profileEmail,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AsterSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AsterRadius.lg),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
        ) {
            Column(content = { content() })
        }
    }
}

@Composable
private fun SettingsRow(
    icon: @Composable (Color) -> Unit,
    label: String,
    value: String? = null,
    onClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = colors.surface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(start = AsterSpacing.md, end = AsterSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            icon(colors.onSurface)
            Text(
                text = label,
                style = typography.bodyLarge,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            if (value != null) {
                Text(
                    text = value,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsFooter() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AsterSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            Text(
                text = stringResource(Res.string.settings_help_support),
                style = typography.bodyMedium,
                color = colors.onSurface,
            )
            Text(
                text = "·",
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(Res.string.settings_privacy_policy),
                style = typography.bodyMedium,
                color = colors.onSurface,
            )
        }
        Text(
            text = stringResource(Res.string.settings_version_note),
            style = typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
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
