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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.NavFavoritesIcon
import com.lovelycatv.aster.ui.component.icon.NavSettingsIcon
import com.lovelycatv.aster.ui.component.icon.NavVaultIcon
import com.lovelycatv.aster.ui.component.icon.ShieldIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultBottomBar() {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outlineVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .padding(horizontal = AsterSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                label = "Vault",
                selected = true,
                modifier = Modifier.weight(1f),
                icon = { tint -> NavVaultIcon(iconSize = AsterSizes.lg, tint = tint) },
            )
            BottomNavItem(
                label = "Favorites",
                selected = false,
                modifier = Modifier.weight(1f),
                icon = { tint -> NavFavoritesIcon(iconSize = AsterSizes.lg, tint = tint) },
            )
            BottomNavItem(
                label = "Security",
                selected = false,
                modifier = Modifier.weight(1f),
                icon = { tint -> ShieldIcon(iconSize = AsterSizes.lg, tint = tint) },
            )
            BottomNavItem(
                label = "Settings",
                selected = false,
                modifier = Modifier.weight(1f),
                icon = { tint -> NavSettingsIcon(iconSize = AsterSizes.lg, tint = tint) },
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 132.dp, height = 4.dp)
                    .clip(RoundedCornerShape(AsterRadius.xs))
                    .background(colors.primary),
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: @Composable (Color) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.onBackground else colors.onSurfaceVariant
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
    ) {
        icon(tint)
        Text(
            text = label,
            style = if (selected) {
                MaterialTheme.typography.labelSmall.copy(fontWeight = AsterFontWeight.semiBold)
            } else {
                MaterialTheme.typography.labelSmall
            },
            color = tint,
        )
    }
}

@Preview
@Composable
private fun VaultBottomBarPreview() {
    AsterTheme {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            VaultBottomBar()
        }
    }
}
