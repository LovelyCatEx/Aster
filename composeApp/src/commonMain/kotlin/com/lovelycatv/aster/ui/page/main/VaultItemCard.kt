package com.lovelycatv.aster.ui.page.main

import androidx.compose.animation.animateBounds
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.DragHandleIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon
import kotlinx.coroutines.delay

// 拖拽指针与把手坐标逐帧变化，用普通对象持有以免触发重组
private class DragPointer {
    // 拖拽指针相对窗口根的纵坐标
    var rootY: Float? = null
}

private class CoordinatesHolder {
    // 拖拽把手在布局树中的坐标
    var value: LayoutCoordinates? = null
}

@Composable
internal fun VaultItemCardList(
    items: List<VaultItemUi>,
    onItemClick: (String) -> Unit,
    onOtpCopied: () -> Unit,
    onItemLongClick: ((VaultItemUi) -> Unit)? = null,
    selectedIds: Set<String> = emptySet(),
    onItemSelectToggle: ((String) -> Unit)? = null,
    sortMode: Boolean = false,
    order: List<String>? = null,
    onOrderChange: ((List<String>?) -> Unit)? = null,
    scrollState: ScrollState? = null,
    viewport: () -> Rect? = { null },
) {
    // 选中集合非空即处于选择模式，取消最后一项时自动退出
    val selectionMode = selectedIds.isNotEmpty() && onItemSelectToggle != null
    val rowHeights = remember { mutableStateMapOf<String, Int>() }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var dragOrder by remember { mutableStateOf<List<String>?>(null) }
    val dragPointer = remember { DragPointer() }
    val density = LocalDensity.current
    // 退出排序模式时放弃拖拽状态，待应用顺序由父层清除
    LaunchedEffect(sortMode) {
        if (!sortMode) {
            draggingId = null
            dragOffset = 0f
            dragOrder = null
        }
    }
    // 指针靠近视口上下边缘时持续滚动，滚动量补偿到拖拽偏移，保持被拖行跟随指针
    LaunchedEffect(draggingId) {
        if (draggingId == null) return@LaunchedEffect
        val edge = with(density) { 64.dp.toPx() }
        val step = with(density) { 16.dp.toPx() }
        while (true) {
            delay(16L)
            val pointerY = dragPointer.rootY ?: continue
            val bounds = viewport() ?: continue
            val delta = when {
                pointerY < bounds.top + edge -> -step
                pointerY > bounds.bottom - edge -> step
                else -> 0f
            }
            if (delta != 0f) {
                dragOffset += scrollState?.dispatchRawDelta(delta) ?: 0f
            }
        }
    }
    // 拖拽中按本地顺序渲染，松手后沿用父层持有的待应用顺序，集合不一致时回落到传入顺序
    val displayOrder = dragOrder ?: order
    val orderedItems = remember(items, displayOrder) {
        val candidate = displayOrder
        val itemsById = items.associateBy { item -> item.id }
        if (candidate == null || candidate.size != items.size || candidate.any { id -> id !in itemsById }) {
            items
        } else {
            candidate.mapNotNull { id -> itemsById[id] }
        }
    }
    val onDragStart: (String) -> Unit = { id ->
        draggingId = id
        dragOffset = 0f
        dragPointer.rootY = null
        dragOrder = order ?: items.map { item -> item.id }
    }
    val onDrag: (String, Float, Float?) -> Unit = { id, deltaY, pointerY ->
        dragPointer.rootY = pointerY
        dragOffset += deltaY
        val height = rowHeights[id] ?: 0
        if (height > 0) {
            // 向下越过下一行中线时与下一行交换，向上同理，交换后修正偏移保持行跟随指针
            while (true) {
                val currentOrder = dragOrder ?: break
                val index = currentOrder.indexOf(id)
                if (index < 0) break
                val nextId = currentOrder.getOrNull(index + 1) ?: break
                val nextHeight = rowHeights[nextId] ?: break
                if (dragOffset <= (height + nextHeight) / 2f) break
                dragOrder = currentOrder.toMutableList().apply { add(index + 1, removeAt(index)) }
                dragOffset -= nextHeight
            }
            while (true) {
                val currentOrder = dragOrder ?: break
                val index = currentOrder.indexOf(id)
                if (index <= 0) break
                val previousId = currentOrder[index - 1]
                val previousHeight = rowHeights[previousId] ?: break
                if (dragOffset >= -(height + previousHeight) / 2f) break
                dragOrder = currentOrder.toMutableList().apply { add(index - 1, removeAt(index)) }
                dragOffset += previousHeight
            }
        }
    }
    // 松手后把顺序交给父层作为待应用顺序，是否写库由顶部栏的确认按钮决定
    val onDragEnd: () -> Unit = {
        val finished = dragOrder
        draggingId = null
        dragOffset = 0f
        dragPointer.rootY = null
        dragOrder = null
        if (finished != null) {
            onOrderChange?.invoke(finished)
        }
    }
    val onDragCancel: () -> Unit = {
        draggingId = null
        dragOffset = 0f
        dragPointer.rootY = null
        dragOrder = null
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        // 行交换后其余行在 lookahead 坐标系内动画让位，被拖行由拖拽偏移跟随指针
        LookaheadScope {
            val lookaheadScope = this
            Column {
                orderedItems.forEachIndexed { index, item ->
                    key(item.id) {
                        VaultItemRow(
                            item = item,
                            onClick = { onItemClick(item.id) },
                            onOtpCopied = onOtpCopied,
                            onLongClick = onItemLongClick?.let { handler -> { handler(item) } },
                            selectionMode = selectionMode,
                            selected = item.id in selectedIds,
                            onSelectToggle = onItemSelectToggle?.let { toggle -> { toggle(item.id) } },
                            sortMode = sortMode,
                            dragging = item.id == draggingId,
                            dragOffset = dragOffset,
                            onMeasured = { height -> rowHeights[item.id] = height },
                            dragHandle = if (sortMode && onOrderChange != null) {
                                {
                                    VaultItemDragHandle(
                                        onDragStart = { onDragStart(item.id) },
                                        onDrag = { deltaY, pointerY -> onDrag(item.id, deltaY, pointerY) },
                                        onDragEnd = onDragEnd,
                                        onDragCancel = onDragCancel,
                                    )
                                }
                            } else {
                                null
                            },
                            modifier = if (item.id == draggingId) Modifier else Modifier.animateBounds(lookaheadScope),
                        )
                    }
                    if (index != orderedItems.lastIndex) {
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultItemDragHandle(
    onDragStart: () -> Unit,
    onDrag: (Float, Float?) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
) {
    val coordinates = remember { CoordinatesHolder() }
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDragCancel by rememberUpdatedState(onDragCancel)
    Box(
        modifier = Modifier
            .size(48.dp)
            .onGloballyPositioned { layoutCoordinates -> coordinates.value = layoutCoordinates }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { currentOnDragStart() },
                    onDragEnd = { currentOnDragEnd() },
                    onDragCancel = { currentOnDragCancel() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val rootY = coordinates.value?.localToRoot(change.position)?.y
                        currentOnDrag(dragAmount.y, rootY)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        DragHandleIcon(iconSize = 24.dp, tint = LocalContentColor.current)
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
    sortMode: Boolean = false,
    dragging: Boolean = false,
    dragOffset: Float = 0f,
    onMeasured: ((Int) -> Unit)? = null,
    dragHandle: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val clipboard = LocalClipboardManager.current
    // 选中行底色为 secondaryContainer，次要文字与图标同步改用其上的前景角色
    val secondaryTextColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
    val interactionModifier = when {
        // 排序模式下行不响应点击与长按，仅拖拽把手可交互
        sortMode -> Modifier
        selectionMode && onSelectToggle != null -> Modifier.toggleable(
            value = selected,
            role = Role.Checkbox,
            onValueChange = { onSelectToggle() },
        )

        onLongClick != null -> Modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick)
        else -> Modifier.clickable(onClick = onClick)
    }
    val rowModifier = modifier
        .then(interactionModifier)
        .then(if (onMeasured != null) Modifier.onSizeChanged { onMeasured(it.height) } else Modifier)
        .then(
            if (dragging) {
                Modifier
                    .zIndex(1f)
                    .graphicsLayer { translationY = dragOffset }
            } else {
                Modifier
            },
        )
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
        trailingContent = when {
            dragHandle != null -> dragHandle
            selectionMode -> null
            else -> {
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
            }
        },
    )
}
