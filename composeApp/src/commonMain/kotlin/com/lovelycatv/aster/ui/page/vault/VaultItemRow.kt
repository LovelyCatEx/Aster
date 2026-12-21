package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultItemRow(item: VaultItemPreview) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (item.otpCode == null) Modifier.height(76.dp) else Modifier)
            .padding(start = AsterSpacing.md, end = AsterSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(AsterRadius.sm))
                .background(colors.surfaceContainerLow),
            contentAlignment = Alignment.Center,
        ) {
            KeyIcon(iconSize = AsterSizes.lg, tint = colors.onSurface)
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
        ) {
            Text(
                text = item.title,
                style = typography.titleLarge,
                color = colors.onSurface,
            )
            Text(
                text = item.subtitle,
                style = typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            if (item.otpCode != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
                ) {
                    Text(
                        text = item.otpCode,
                        style = typography.displayMedium,
                        color = colors.onSurface,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
                    ) {
                        ClockIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
                        Text(
                            text = item.otpSeconds.orEmpty(),
                            style = typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        if (item.otpCode != null) {
            CopyIcon(iconSize = AsterSizes.md, tint = colors.onSurface)
        } else {
            ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurface)
        }
    }
}

@Preview
@Composable
private fun VaultItemRowPreview() {
    AsterTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surface)
                .padding(AsterSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.md),
        ) {
            VaultItemRow(
                VaultItemPreview(
                    title = "Personal email",
                    subtitle = "alex@example.com",
                ),
            )
            VaultItemRow(
                VaultItemPreview(
                    title = "Work account",
                    subtitle = "One-time password",
                    otpCode = "482 196",
                    otpSeconds = "18s",
                ),
            )
        }
    }
}
