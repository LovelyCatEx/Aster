package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.db.entity.ItemEntity
import com.lovelycatv.aster.db.entity.ItemFieldEntity
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaFieldDefinition
import com.lovelycatv.aster.dsl.SchemaFieldKind
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_detail_boolean_false
import com.lovelycatv.aster.resources.vault_detail_boolean_true
import com.lovelycatv.aster.resources.vault_detail_edit
import com.lovelycatv.aster.resources.vault_detail_edit_button
import com.lovelycatv.aster.resources.vault_detail_empty
import com.lovelycatv.aster.resources.vault_detail_title
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.theme.AsterFontWeight
import com.lovelycatv.aster.ui.theme.AsterLetterSpacing
import com.lovelycatv.aster.ui.theme.AsterOpacity
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemDetailScreen(
    detail: ItemDetail,
    schema: SchemaTypeDefinition,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val locale = currentI18nLocale()
    val schemaTitle = resolveSchemaText(schema.displayName, locale)
    val values = remember(detail.fields) {
        detail.fields.associate { field -> field.fieldKey to field.value }
    }
    val fields = schema.fields
        .filter { field -> field.visibleWhen?.isSatisfied(values) ?: true }
        .map { field -> field.resolveDetailLabels(locale) }
    Column(
        modifier = modifier.background(colors.background),
    ) {
        DetailToolbar(onBack = onBack, onEdit = onEdit)
        EditorHeading(
            title = detail.item.title,
            description = schemaTitle,
            icon = {
                when (schema.typeId) {
                    BuiltinTypeIds.BANK_CARD -> CardIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
                    else -> KeyIcon(iconSize = AsterSizes.lg, tint = colors.onPrimary)
                }
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, bottom = AsterSpacing.lg),
        ) {
            DetailFieldCard(fields = fields, values = values)
        }
        DetailEditAction(
            buttonText = stringResource(Res.string.vault_detail_edit_button, schemaTitle),
            onEdit = onEdit,
        )
    }
}

@Composable
private fun DetailToolbar(
    onBack: () -> Unit,
    onEdit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = AsterSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            ChevronRightIcon(
                iconSize = AsterSizes.md,
                tint = colors.onBackground,
                modifier = Modifier.rotate(180f),
            )
        }
        Text(
            text = stringResource(Res.string.vault_detail_title),
            style = typography.labelSmall.copy(
                fontWeight = AsterFontWeight.semiBold,
                letterSpacing = AsterLetterSpacing.wide,
            ),
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onEdit,
            contentPadding = PaddingValues(horizontal = AsterSpacing.sm),
            modifier = Modifier.height(40.dp),
        ) {
            Text(
                text = stringResource(Res.string.vault_detail_edit),
                style = typography.titleMedium,
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun DetailFieldCard(
    fields: List<SchemaFieldDefinition>,
    values: Map<String, String>,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val visibleRows = fields.filter { field -> values[field.key]?.isNotBlank() == true }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AsterRadius.lg),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        if (visibleRows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AsterSpacing.lg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.vault_detail_empty),
                    style = typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        } else {
            Column {
                visibleRows.forEachIndexed { index, field ->
                    DetailFieldRow(field = field, value = values[field.key].orEmpty())
                    if (index != visibleRows.lastIndex) {
                        HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailFieldRow(
    field: SchemaFieldDefinition,
    value: String,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    var revealed by remember(field.key) { mutableStateOf(false) }
    val displayValue = when {
        field.protected && !revealed -> "•".repeat(value.length)
        field.kind == SchemaFieldKind.BOOLEAN -> if (value == "true") {
            stringResource(Res.string.vault_detail_boolean_true)
        } else {
            stringResource(Res.string.vault_detail_boolean_false)
        }
        field.kind == SchemaFieldKind.ENUM -> field.options
            .firstOrNull { option -> option.value == value }
            ?.label
            ?: value

        else -> value
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.md, top = AsterSpacing.md, bottom = AsterSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.md),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
        ) {
            Text(
                text = field.label,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = displayValue,
                style = typography.bodyLarge,
                color = colors.onSurface,
            )
        }
        if (field.protected) {
            IconButton(onClick = { revealed = !revealed }) {
                HiddenIcon(iconSize = AsterSizes.sm, tint = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun DetailEditAction(
    buttonText: String,
    onEdit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onEdit,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AsterSpacing.lg, end = AsterSpacing.lg, top = AsterSpacing.md, bottom = AsterSpacing.lg)
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            disabledContainerColor = colors.primary.copy(alpha = AsterOpacity.disabled),
            disabledContentColor = colors.onPrimary,
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(
            text = buttonText,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onPrimary,
        )
    }
}

private fun SchemaFieldDefinition.resolveDetailLabels(locale: String): SchemaFieldDefinition = copy(
    label = resolveSchemaText(label, locale),
    options = options.map { option -> option.copy(label = resolveSchemaText(option.label, locale)) },
)

@Preview
@Composable
private fun ItemDetailScreenPreview() {
    val schema = remember {
        SchemaDefinitionParser.parse(
            """
            type("aster.login", "登录凭证") version 1 {
                field("username", text(), "用户名") { required() };
                field("email", email(), "邮箱");
                field("password", text(), "密码") {
                    protected();
                    required();
                    generator(password(length = 20))
                };
                field("notes", multiline(), "备注")
            }
            """.trimIndent(),
        )
    }
    val detail = remember {
        ItemDetail(
            item = ItemEntity(
                id = "item-login",
                vaultId = "vault_default",
                typeId = BuiltinTypeIds.LOGIN,
                title = "Personal email",
                createdAt = 1L,
                updatedAt = 2L,
            ),
            fields = listOf(
                ItemFieldEntity(
                    id = "field-username",
                    itemId = "item-login",
                    fieldKey = "username",
                    value = "alex@example.com",
                ),
                ItemFieldEntity(
                    id = "field-password",
                    itemId = "item-login",
                    fieldKey = "password",
                    value = "p4ssw0rd-secret",
                ),
            ),
        )
    }
    AsterTheme {
        ItemDetailScreen(
            detail = detail,
            schema = schema,
            onBack = {},
            onEdit = {},
        )
    }
}
