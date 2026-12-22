package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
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
    Scaffold(
        modifier = modifier,
        topBar = {
            AsterTopAppBar(
                title = stringResource(Res.string.vault_detail_title),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        ChevronRightIcon(
                            iconSize = 24.dp,
                            tint = LocalContentColor.current,
                            modifier = Modifier.rotate(180f),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onEdit) {
                        Text(text = stringResource(Res.string.vault_detail_edit))
                    }
                },
            )
        },
        bottomBar = {
            Button(
                onClick = onEdit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(text = stringResource(Res.string.vault_detail_edit_button, schemaTitle))
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EditorHeading(
                title = detail.item.title,
                description = schemaTitle,
                icon = {
                    when (schema.typeId) {
                        BuiltinTypeIds.BANK_CARD -> CardIcon(iconSize = 24.dp, tint = colors.onPrimaryContainer)
                        else -> KeyIcon(iconSize = 24.dp, tint = colors.onPrimaryContainer)
                    }
                },
            )
            DetailFieldCard(fields = fields, values = values)
        }
    }
}

@Composable
private fun DetailFieldCard(
    fields: List<SchemaFieldDefinition>,
    values: Map<String, String>,
) {
    val typography = MaterialTheme.typography
    val visibleRows = fields.filter { field -> values[field.key]?.isNotBlank() == true }
    Card(modifier = Modifier.fillMaxWidth()) {
        if (visibleRows.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(Res.string.vault_detail_empty),
                    style = typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            Column {
                visibleRows.forEachIndexed { index, field ->
                    DetailFieldRow(field = field, value = values[field.key].orEmpty())
                    if (index != visibleRows.lastIndex) {
                        HorizontalDivider()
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
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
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
                HiddenIcon(iconSize = 24.dp, tint = LocalContentColor.current)
            }
        }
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
