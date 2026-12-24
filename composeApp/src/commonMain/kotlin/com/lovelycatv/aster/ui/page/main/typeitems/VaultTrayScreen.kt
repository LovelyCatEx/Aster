package com.lovelycatv.aster.ui.page.main.typeitems

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.page.main.MainTabs
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.mainTabLabel
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme

// 收纳箱页：承载被收纳的类型条目页，底部以标签切换各个子页面
@Composable
internal fun VaultTrayScreen(
    items: List<VaultItemUi>,
    onItemClick: (Long) -> Unit,
    onOtpCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val trayTabs = MainTabs.trayTabs
    var selectedTab by remember { mutableStateOf(trayTabs.first()) }
    Column(modifier = modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            VaultTypeItemsScreen(
                items = items,
                typeId = selectedTab.typeId.orEmpty(),
                onItemClick = onItemClick,
                onOtpCopied = onOtpCopied,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // 切换控件置于页面底部，紧贴底部栏上方
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            trayTabs.forEach { tab ->
                FilterChip(
                    selected = tab == selectedTab,
                    onClick = { selectedTab = tab },
                    label = { Text(text = mainTabLabel(tab)) },
                )
            }
        }
    }
}

@Preview
@Composable
private fun VaultTrayScreenPreview() {
    AsterTheme {
        VaultTrayScreen(
            items = previewVaultHomeState.items,
            onItemClick = {},
            onOtpCopied = {},
            modifier = Modifier.fillMaxSize(),
        )
    }
}
