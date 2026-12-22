package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaFieldDefinition
import com.lovelycatv.aster.dsl.SchemaFieldKind
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.RefreshIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlin.random.Random

@Composable
internal fun SchemaEditorScreen(
    schema: SchemaTypeDefinition,
    vaultName: String,
    onCancel: () -> Unit,
    onSave: (title: String, fields: Map<String, String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var title by remember(schema.typeId) { mutableStateOf("") }
    var values by remember(schema.typeId) { mutableStateOf(emptyMap<String, String>()) }
    val requiredSatisfied = schema.fields.all { field ->
        val required = field.required || field.requiredWhen?.isSatisfied(values) == true
        !required || values[field.key].orEmpty().isNotBlank()
    }

    Column(
        modifier = modifier.background(colors.background),
    ) {
        VaultStatusBar()
        EditorToolbar(onCancel = onCancel)
        EditorHeading(
            title = schema.displayName,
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
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.lg),
        ) {
            EditorVaultDestination(vaultName = vaultName)
            EditorField(
                label = "Item name",
                value = title,
                onValueChange = { title = it },
                placeholder = schema.displayName,
            )
            schema.fields.forEach { field ->
                key(field.key) {
                    SchemaFieldInput(
                        field = field,
                        value = values[field.key].orEmpty(),
                        onValueChange = { value -> values = values + (field.key to value) },
                    )
                }
            }
        }
        EditorSaveActions(
            buttonText = "保存${schema.displayName}",
            enabled = title.isNotBlank() && requiredSatisfied,
            onSave = {
                val fields = buildMap {
                    schema.fields.forEach { field ->
                        val raw = values[field.key].orEmpty()
                        if (raw.isBlank()) return@forEach
                        val stored = storedFieldValue(field, raw)
                        if (stored.isNotBlank()) put(field.key, stored)
                    }
                }
                onSave(title.trim(), fields)
            },
        )
    }
}

@Composable
private fun SchemaFieldInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
    when (field.kind) {
        SchemaFieldKind.ENUM -> SchemaEnumInput(field, value, onValueChange)
        SchemaFieldKind.REFERENCE -> SchemaReferenceInput(field)
        else -> SchemaTextInput(field, value, onValueChange)
    }
}

@Composable
private fun SchemaReferenceInput(field: SchemaFieldDefinition) {
    EditorField(
        label = field.label,
        value = "",
        onValueChange = {},
        readOnly = true,
        placeholder = field.referenceTypeId?.let { typeId -> "引用 $typeId" }.orEmpty(),
    )
}

@Composable
private fun SchemaTextInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var revealed by remember(field.key) { mutableStateOf(false) }
    val isCardNumber = field.format?.contains('#') == true
    val isExpiry = field.kind == SchemaFieldKind.DATE && field.format == "MM/yy"
    val keyboardOptions = when (field.kind) {
        SchemaFieldKind.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email)
        SchemaFieldKind.PHONE -> KeyboardOptions(keyboardType = KeyboardType.Phone)
        SchemaFieldKind.URL -> KeyboardOptions(keyboardType = KeyboardType.Uri)
        SchemaFieldKind.DATE -> KeyboardOptions(keyboardType = KeyboardType.Number)
        else -> KeyboardOptions.Default
    }
    val placeholder = when (field.kind) {
        SchemaFieldKind.EMAIL -> "name@example.com"
        SchemaFieldKind.PHONE -> "+1 555 000 0000"
        SchemaFieldKind.URL -> "https://example.com"
        SchemaFieldKind.DATE -> field.format ?: "MM/YY"
        else -> ""
    }
    val transformation = when {
        isCardNumber -> CardNumberTransformation(revealed = revealed)
        isExpiry -> ExpiryTransformation()
        field.protected && !revealed -> PasswordVisualTransformation()
        else -> VisualTransformation.None
    }
    val filteredChange: (String) -> Unit = { input ->
        val next = when {
            isCardNumber -> input.filter(Char::isDigit).take(field.format.orEmpty().count { it == '#' })
            isExpiry -> input.filter(Char::isDigit).take(4)
            field.kind == SchemaFieldKind.PHONE -> input.filter { char ->
                char.isDigit() || char in "+-() "
            }
            field.kind == SchemaFieldKind.DATE -> input.filter(Char::isDigit).take(8)
            else -> input
        }
        onValueChange(next)
    }
    val trailing: (@Composable () -> Unit)? = if (field.protected) {
        {
            IconButton(onClick = { revealed = !revealed }) {
                HiddenIcon(
                    iconSize = AsterSizes.sm,
                    tint = colors.onSurfaceVariant,
                )
            }
        }
    } else {
        null
    }

    val fieldContent: @Composable () -> Unit = {
        EditorField(
            label = field.label,
            value = value,
            onValueChange = filteredChange,
            placeholder = placeholder,
            singleLine = field.kind != SchemaFieldKind.MULTILINE,
            minLines = if (field.kind == SchemaFieldKind.MULTILINE) 3 else 1,
            keyboardOptions = keyboardOptions,
            visualTransformation = transformation,
            trailing = trailing,
        )
    }

    if (field.protected && field.generator?.name == "password") {
        Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm)) {
            fieldContent()
            PasswordStrengthRow(
                password = value,
                onGenerate = { onValueChange(generatePassword(field.generator?.length ?: 20)) },
            )
        }
    } else {
        fieldContent()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SchemaEnumInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm)) {
        Text(
            text = field.label,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            field.options.forEach { option ->
                val selected = value == option.value
                FilterChip(
                    selected = selected,
                    onClick = { onValueChange(option.value) },
                    shape = RoundedCornerShape(AsterRadius.xl),
                    label = {
                        Text(
                            text = option.label,
                            style = typography.labelMedium,
                            color = if (selected) colors.onPrimary else colors.secondary,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = colors.background,
                        labelColor = colors.secondary,
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = colors.outline,
                        selectedBorderColor = colors.primary,
                    ),
                )
            }
        }
    }
}

@Composable
private fun PasswordStrengthRow(
    password: String,
    onGenerate: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val strength = when {
        password.length >= 16 -> 4
        password.length >= 10 -> 3
        password.length >= 6 -> 2
        password.isNotEmpty() -> 1
        else -> 0
    }
    val strengthLabel = when (strength) {
        4 -> "Strong"
        3 -> "Medium"
        2 -> "Fair"
        else -> "Weak"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(AsterSpacing.xs)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(width = 10.dp, height = 3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (index < strength) colors.onSurfaceVariant else colors.outlineVariant,
                        ),
                )
            }
        }
        Text(
            text = strengthLabel,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.weight(1f))
        TextButton(
            onClick = onGenerate,
            contentPadding = PaddingValues(0.dp),
        ) {
            RefreshIcon(iconSize = AsterSizes.sm, tint = colors.onBackground)
            Spacer(modifier = Modifier.width(AsterSpacing.xs))
            Text(
                text = "Generate password",
                style = typography.labelMedium,
                color = colors.onBackground,
            )
        }
    }
}

private fun storedFieldValue(
    field: SchemaFieldDefinition,
    raw: String,
): String = when {
    field.kind == SchemaFieldKind.DATE && field.format == "MM/yy" && raw.length == 4 -> {
        "${raw.take(2)}/${raw.drop(2)}"
    }
    field.protected -> raw
    else -> raw.trim()
}

private const val PASSWORD_ALPHABET =
    "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*"

private fun generatePassword(length: Int = 20): String =
    buildString(length) {
        repeat(length) {
            append(PASSWORD_ALPHABET[Random.nextInt(PASSWORD_ALPHABET.length)])
        }
    }

private class CardNumberTransformation(private val revealed: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val groups = digits.chunked(4)
        val shown = groups.mapIndexed { index, group ->
            if (revealed || index == groups.lastIndex) group else "•".repeat(group.length)
        }.joinToString("  ")
        return TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
    }
}

private class ExpiryTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val shown = when {
            digits.isEmpty() -> ""
            digits.length <= 2 -> digits
            else -> "${digits.take(2)} / ${digits.drop(2)}"
        }
        return TransformedText(AnnotatedString(shown), OffsetMapping.Identity)
    }
}

@Preview
@Composable
private fun SchemaEditorScreenPreview() {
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
    AsterTheme {
        SchemaEditorScreen(
            schema = schema,
            vaultName = previewVaultHomeState.vaultName,
            onCancel = {},
            onSave = { _, _ -> },
        )
    }
}
