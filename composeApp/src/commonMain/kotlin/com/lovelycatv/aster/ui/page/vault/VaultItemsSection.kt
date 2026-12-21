package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.AsterChip
import com.lovelycatv.aster.ui.component.AsterSearchField
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
internal fun VaultItemsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AsterSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
    ) {
        AsterSearchField(placeholder = "Search your vault")
        VaultCategoryChips()
        VaultItemList()
        VaultPrivacyNote()
        Spacer(modifier = Modifier.height(AsterSpacing.sm))
    }
}

@Composable
private fun VaultCategoryChips() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        sampleCategories.forEach { chip ->
            AsterChip(
                label = chip.label,
                count = chip.count,
                selected = chip.selected,
            )
        }
    }
}

@Preview
@Composable
private fun VaultItemsSectionPreview() {
    AsterTheme {
        Column(Modifier.background(MaterialTheme.colorScheme.background)) {
            VaultItemsSection()
        }
    }
}
