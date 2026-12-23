package com.lovelycatv.aster.ui.page.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon

@Composable
internal fun VaultItemCardList(
    items: List<VaultItemUi>,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: ((VaultItemUi) -> Unit)? = null,
    selectedIds: Set<String> = emptySet(),
    onItemSelectToggle: ((String) -> Unit)? = null,
) {
    // 选中集合非空即进入选择模式，取消最后一项时自动退出
    val selectionMode = selectedIds.isNotEmpty() && onItemSelectToggle != null
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column {
            items.forEachIndexed { index, item ->
                VaultItemRow(
                    item = item,
                    onClick = { onItemClick(item.id) },
                    onOtpCopied = onOtpCopied,
                    onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                    selectionMode = selectionMode,
                    selected = item.id in selectedIds,
                    onSelectToggle = onItemSelectToggle?.let { toggle -> { toggle(item.id) } },
                )
                if (index != items.lastIndex) {
                    HorizontalDivider()
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun VaultItemRow(
    item: VaultItemUi,
    onClick: () -> Unit,
    onOtpCopied: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    onSelectToggle: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val clipboard = LocalClipboardManager.current
    // 选中行底色为 secondaryContainer，次要文字与图标同步改用其上的前景角色
    val secondaryTextColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
    val rowModifier = when {
        selectionMode && onSelectToggle != null -> Modifier.toggleable(
            value = selected,
            role = Role.Checkbox,
            onValueChange = { onSelectToggle() },
        )

        onLongClick != null -> Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
        else -> Modifier.clickable(onClick = onClick)
    }
    ListItem(
        modifier = rowModifier,
        colors = ListItemDefaults.colors(
            containerColor = if (selected) colors.secondaryContainer else Color.Transparent,
            headlineColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
            supportingColor = secondaryTextColor,
        ),
        headlineContent = {
            Text(
                text = item.title,
                style = typography.titleMedium,
            )
        },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = item.subtitle,
                    style = typography.bodySmall,
                    color = secondaryTextColor,
                )
                if (item.otpCode != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = item.otpCode,
                            style = typography.titleMedium,
                        )
                        ClockIcon(iconSize = 16.dp, tint = secondaryTextColor)
                        Text(
                            text = item.otpSeconds.orEmpty(),
                            style = typography.labelSmall,
                            color = secondaryTextColor,
                        )
                    }
                }
            }
        },
        leadingContent = {
            if (selectionMode) {
                // 选择模式下属标位置让给勾选框，整行由 toggleable 负责点选
                Checkbox(checked = selected, onCheckedChange = null)
            } else {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AsterTypeIcon(
                            name = item.icon,
                            tint = colors.onSecondaryContainer,
                        )
                    }
                }
            }
        },
        trailingContent = if (selectionMode) {
            null
        } else {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.favorite) {
                        StarIcon(iconSize = 24.dp, tint = colors.primary, filled = true)
                    }
                    if (item.otpCode != null) {
                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(item.otpCode.filter { it.isDigit() }))
                                onOtpCopied()
                            },
                        ) {
                            CopyIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ChevronRightIcon(iconSize = 24.dp, tint = colors.onSurfaceVariant)
                        }
                    }
                }
            }
        },
    )
}
