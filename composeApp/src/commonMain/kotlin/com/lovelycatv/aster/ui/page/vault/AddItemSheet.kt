package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme

private data class AddItemOption(
    val typeId: String?,
    val title: String,
    val description: String,
    val enabled: Boolean = true,
)

private val addItemOptions = listOf(
    AddItemOption(
        typeId = BuiltinTypeIds.LOGIN,
        title = "Login",
        description = "Account usernames and passwords",
    ),
    AddItemOption(
        typeId = BuiltinTypeIds.TOTP,
        title = "One-time password",
        description = "Verification codes for your accounts",
        enabled = false,
    ),
    AddItemOption(
        typeId = BuiltinTypeIds.BANK_CARD,
        title = "Bank card",
        description = "Card details, expiry date, and CVV",
    ),
    AddItemOption(
        typeId = null,
        title = "Secure note",
        description = "Recovery codes and anything private",
        enabled = false,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddItemSheet(
    onDismiss: () -> Unit,
    onSelectType: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = colors.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AsterSpacing.md, bottom = AsterSpacing.sm),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .background(colors.outline, RoundedCornerShape(2.dp)),
                )
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
                ) {
                    Text(
                        text = "Add an item",
                        style = typography.headlineLarge,
                        color = colors.onBackground,
                    )
                    Text(
                        text = "Choose what you'd like to keep safe.",
                        style = typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                ) {
                    CloseIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.md)) {
                addItemOptions.forEach { option ->
                    AddItemOptionRow(
                        option = option,
                        onClick = { option.typeId?.let(onSelectType) },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm, Alignment.CenterHorizontally),
            ) {
                HiddenIcon(iconSize = AsterSizes.xs, tint = colors.onSurfaceVariant)
                Text(
                    text = "Only you can access what you save.",
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 134.dp, height = 5.dp)
                        .background(colors.primary, RoundedCornerShape(AsterRadius.xs)),
                )
            }
        }
    }
}

@Composable
private fun AddItemOptionRow(
    option: AddItemOption,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Surface(
        onClick = onClick,
        enabled = option.enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        shape = RoundedCornerShape(AsterRadius.lg),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = AsterSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.surfaceContainerLow, RoundedCornerShape(AsterRadius.sm)),
                contentAlignment = Alignment.Center,
            ) {
                KeyIcon(iconSize = AsterSizes.lg, tint = colors.onSurface)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
            ) {
                Text(
                    text = option.title,
                    style = typography.headlineMedium,
                    color = colors.onSurface,
                )
                Text(
                    text = option.description,
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
            ChevronRightIcon(iconSize = AsterSizes.sm, tint = colors.onSurface)
        }
    }
}

@Preview
@Composable
private fun AddItemSheetPreview() {
    AsterTheme {
        AddItemSheet(
            onDismiss = {},
            onSelectType = {},
        )
    }
}
