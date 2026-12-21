package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.SortIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultItemList() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.md)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "All items",
                style = typography.headlineMedium,
                color = colors.onBackground,
            )
            Spacer(modifier = Modifier.width(AsterSpacing.sm))
            Text(
                text = "Recently used",
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            SortIcon(iconSize = AsterSizes.sm, tint = colors.onBackground)
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(AsterRadius.lg))
                .background(colors.surface)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(AsterRadius.lg)),
        ) {
            sampleItems.forEachIndexed { index, item ->
                VaultItemRow(item)
                if (index != sampleItems.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.outlineVariant),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun VaultItemListPreview() {
    AsterTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(AsterSpacing.lg),
        ) {
            VaultItemList()
        }
    }
}
