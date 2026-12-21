package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.BatteryIcon
import com.lovelycatv.aster.ui.component.icon.CellularIcon
import com.lovelycatv.aster.ui.component.icon.WifiIcon
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultStatusBar() {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = AsterSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "9:41",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onBackground,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            CellularIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
            WifiIcon(iconSize = AsterSizes.md, tint = colors.onBackground)
            BatteryIcon(iconSize = AsterSizes.lg, tint = colors.onBackground)
        }
    }
}

@Preview
@Composable
private fun VaultStatusBarPreview() {
    AsterTheme {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            VaultStatusBar()
        }
    }
}
