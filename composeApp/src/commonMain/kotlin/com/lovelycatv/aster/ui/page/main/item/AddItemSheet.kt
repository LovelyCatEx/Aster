package com.lovelycatv.aster.ui.page.main.item

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.add_item_folder
import com.lovelycatv.aster.resources.add_item_subtitle
import com.lovelycatv.aster.resources.add_item_title
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.component.icon.FolderIcon
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddItemSheet(
    types: List<SchemaTypeDefinition>,
    onDismiss: () -> Unit,
    onSelectType: (String) -> Unit,
    onCreateFolder: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.add_item_title),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = stringResource(Res.string.add_item_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    CloseIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
            }
            AddItemFolderRow(onClick = onCreateFolder)
            types
                .filterNot { type -> InternalTypeIds.isInternal(type.typeId) }
                .forEach { type ->
                    AddItemOptionRow(
                        type = type,
                        onClick = { onSelectType(type.typeId) },
                    )
                }
        }
    }
}

@Composable
private fun AddItemFolderRow(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    FolderIcon(iconSize = 24.dp, tint = colors.onSecondaryContainer)
                }
            }
        },
        headlineContent = { Text(text = stringResource(Res.string.add_item_folder)) },
        trailingContent = {
            ChevronRightIcon(iconSize = 24.dp, tint = LocalContentColor.current)
        },
    )
}

@Composable
private fun AddItemOptionRow(
    type: SchemaTypeDefinition,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val locale = currentI18nLocale()
    val summary = type.subtitle
        ?.let { subtitle -> resolveSchemaText(subtitle, locale) }
        ?.takeIf { text -> text.isNotBlank() }
        ?: type.fields
            .take(3)
            .joinToString(" · ") { field -> resolveSchemaText(field.label, locale) }
            .let { labels ->
                if (type.fields.size > 3) "$labels…" else labels
            }
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AsterTypeIcon(
                        name = type.icon,
                        tint = colors.onSecondaryContainer,
                    )
                }
            }
        },
        headlineContent = { Text(text = resolveSchemaText(type.displayName, locale)) },
        supportingContent = if (summary.isNotBlank()) {
            { Text(text = summary) }
        } else {
            null
        },
        trailingContent = {
            ChevronRightIcon(iconSize = 24.dp, tint = LocalContentColor.current)
        },
    )
}

@Preview
@Composable
private fun AddItemSheetPreview() {
    val types = remember {
        listOf(
            SchemaDefinitionParser.parse(
                """
                type(typeId = "aster.login", label = "登录凭证", icon = icon("key")) version 1 {
                    field(key = "username", type = text(), label = "用户名");
                    field(key = "email", type = email(), label = "邮箱");
                    field(key = "phone", type = phone(), label = "手机号");
                    field(key = "password", type = text(), label = "密码")
                }
                """.trimIndent(),
            ),
            SchemaDefinitionParser.parse(
                """
                type(typeId = "aster.bank_card", label = "银行卡", icon = icon("card")) version 1 {
                    field(key = "card_kind", type = enum("debit" to "储蓄卡", "credit" to "信用卡"), label = "卡种");
                    field(key = "network", type = enum("unionpay" to "银联", "visa" to "Visa"), label = "卡组织");
                    field(key = "cardholder", type = text(), label = "持卡人")
                }
                """.trimIndent(),
            ),
        )
    }
    AsterTheme {
        AddItemSheet(
            types = types,
            onDismiss = {},
            onSelectType = {},
            onCreateFolder = {},
        )
    }
}
