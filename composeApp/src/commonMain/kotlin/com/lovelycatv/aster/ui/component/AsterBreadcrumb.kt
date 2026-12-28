package com.lovelycatv.aster.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon

@Composable
internal fun AsterBreadcrumb(
    labels: List<String>,
    showBackAtRoot: Boolean,
    onNavigate: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(labels, scroll.maxValue) {
        scroll.scrollTo(scroll.maxValue)
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showBackAtRoot || labels.size > 1) {
            IconButton(
                enabled = labels.size > 1,
                onClick = { onNavigate(labels.lastIndex - 1) },
            ) {
                ChevronRightIcon(
                    iconSize = 24.dp,
                    tint = LocalContentColor.current,
                    modifier = Modifier.rotate(180f),
                )
            }
        }
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(scroll),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            labels.forEachIndexed { index, label ->
                if (index > 0) {
                    ChevronRightIcon(iconSize = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val current = index == labels.lastIndex
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (current) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable(enabled = !current) { onNavigate(index) }
                        .padding(4.dp),
                )
            }
        }
    }
}
