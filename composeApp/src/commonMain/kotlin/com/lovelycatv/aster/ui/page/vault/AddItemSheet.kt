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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.add_item_footer
import com.lovelycatv.aster.resources.add_item_subtitle
import com.lovelycatv.aster.resources.add_item_title
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.CloseIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddItemSheet(
    types: List<SchemaTypeDefinition>,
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
                        text = stringResource(Res.string.add_item_title),
                        style = typography.headlineLarge,
                        color = colors.onBackground,
                    )
                    Text(
                        text = stringResource(Res.string.add_item_subtitle),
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
                types.forEach { type ->
                    AddItemOptionRow(
                        type = type,
                        onClick = { onSelectType(type.typeId) },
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
                    text = stringResource(Res.string.add_item_footer),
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
    type: SchemaTypeDefinition,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val locale = currentI18nLocale()
    val summary = type.fields
        .take(3)
        .joinToString(" · ") { field -> resolveSchemaText(field.label, locale) }
        .let { labels ->
            if (type.fields.size > 3) "$labels…" else labels
        }
    Surface(
        onClick = onClick,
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
                    text = resolveSchemaText(type.displayName, locale),
                    style = typography.headlineMedium,
                    color = colors.onSurface,
                )
                Text(
                    text = summary,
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
    val types = remember {
        listOf(
            SchemaDefinitionParser.parse(
                """
                type("aster.login", "登录凭证") version 1 {
                    field("username", text(), "用户名");
                    field("email", email(), "邮箱");
                    field("phone", phone(), "手机号");
                    field("password", text(), "密码")
                }
                """.trimIndent(),
            ),
            SchemaDefinitionParser.parse(
                """
                type("aster.bank_card", "银行卡") version 1 {
                    field("card_kind", enum("debit" to "储蓄卡", "credit" to "信用卡"), "卡种");
                    field("network", enum("unionpay" to "银联", "visa" to "Visa"), "卡组织");
                    field("cardholder", text(), "持卡人")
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
        )
    }
}
