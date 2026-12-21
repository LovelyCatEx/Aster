package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultSecurityCard() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.xl)
            .clip(RoundedCornerShape(AsterRadius.xxl))
            .background(colors.primary)
            .padding(AsterSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            ShieldIcon(
                iconSize = AsterSizes.md,
                tint = colors.onPrimary.copy(alpha = AsterOpacity.high),
                checked = true,
            )
            Text(
                text = "Your essentials. Only yours.",
                style = typography.titleMedium,
                color = colors.onPrimary.copy(alpha = AsterOpacity.high),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            Text(
                text = "24",
                style = typography.displayLarge,
                color = colors.onPrimary,
            )
            Text(
                text = "items protected",
                style = typography.bodyMedium,
                color = colors.onPrimary.copy(alpha = AsterOpacity.faint),
                modifier = Modifier.weight(1f),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
            ) {
                LockIcon(
                    iconSize = AsterSizes.xs,
                    tint = colors.onPrimary.copy(alpha = AsterOpacity.medium),
                )
                Text(
                    text = "Encrypted",
                    style = typography.labelSmall,
                    color = colors.onPrimary.copy(alpha = AsterOpacity.medium),
                )
            }
        }
    }
}

@Preview
@Composable
private fun VaultSecurityCardPreview() {
    AsterTheme {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            VaultSecurityCard()
        }
    }
}
