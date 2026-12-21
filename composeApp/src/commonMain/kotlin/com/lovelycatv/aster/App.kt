package com.lovelycatv.aster

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.lovelycatv.aster.ui.page.vault.VaultScreen
import com.lovelycatv.aster.ui.theme.AsterTheme

@Preview
@Composable
fun App() {
    AsterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            VaultScreen(modifier = Modifier.fillMaxSize())
        }
    }
}
