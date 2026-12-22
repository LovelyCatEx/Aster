package com.lovelycatv.aster

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lovelycatv.aster.db.AsterDatabase
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.ui.page.vault.VaultHost
import com.lovelycatv.aster.ui.page.vault.VaultScreen
import com.lovelycatv.aster.ui.page.vault.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme

@Composable
fun App(database: AsterDatabase) {
    val vaultService = remember(database) { VaultService(database.vaultDao()) }
    val itemService = remember(database) { ItemService(database) }
    AsterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            VaultHost(
                vaultService = vaultService,
                itemService = itemService,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    AsterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            VaultScreen(state = previewVaultHomeState, modifier = Modifier.fillMaxSize())
        }
    }
}
