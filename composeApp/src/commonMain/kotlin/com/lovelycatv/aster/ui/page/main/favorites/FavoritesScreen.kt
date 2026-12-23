package com.lovelycatv.aster.ui.page.main.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_favorites_empty
import com.lovelycatv.aster.ui.page.main.VaultItemCardList
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FavoritesScreen(
    items: List<VaultItemUi>,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: (VaultItemUi) -> Unit,
    selectedIds: Set<String>,
    onItemSelectToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        if (items.isEmpty()) {
            Text(
                text = stringResource(Res.string.vault_favorites_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            )
        } else {
            VaultItemCardList(
                items = items,
                onItemClick = onItemClick,
                onOtpCopied = onOtpCopied,
                onItemLongClick = onItemLongClick,
                selectedIds = selectedIds,
                onItemSelectToggle = onItemSelectToggle,
            )
        }
    }
}

@Preview
@Composable
private fun FavoritesScreenPreview() {
    AsterTheme {
        FavoritesScreen(
            items = previewVaultHomeState.items.filter { item -> item.favorite },
            onItemClick = {},
            onOtpCopied = {},
            onItemLongClick = {},
            selectedIds = emptySet(),
            onItemSelectToggle = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
