package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.common.PhoneCountry
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaFieldDefinition
import com.lovelycatv.aster.dsl.SchemaFieldKind
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_editor_edit_item
import com.lovelycatv.aster.resources.vault_editor_generate_password
import com.lovelycatv.aster.resources.vault_editor_item_name
import com.lovelycatv.aster.resources.vault_editor_new_item
import com.lovelycatv.aster.resources.vault_editor_reference_placeholder
import com.lovelycatv.aster.resources.vault_editor_save_button
import com.lovelycatv.aster.resources.vault_editor_strength_fair
import com.lovelycatv.aster.resources.vault_editor_strength_medium
import com.lovelycatv.aster.resources.vault_editor_strength_strong
import com.lovelycatv.aster.resources.vault_editor_strength_weak
import com.lovelycatv.aster.ui.component.icon.CardIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.RefreshIcon
import com.lovelycatv.aster.ui.theme.AsterRadius
import com.lovelycatv.aster.ui.theme.AsterSizes
import com.lovelycatv.aster.ui.theme.AsterSpacing
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlin.random.Random
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SchemaEditorScreen(
    schema: SchemaTypeDefinition,
    vaultName: String,
    onCancel: () -> Unit,
    onSave: (title: String, fields: Map<String, String>) -> Unit,
    modifier: Modifier = Modifier,
    itemId: String? = null,
    initialTitle: String = "",
    initialFields: Map<String, String> = emptyMap(),
) {
    val colors = MaterialTheme.colorScheme
    val locale = currentI18nLocale()
    val schemaTitle = resolveSchemaText(schema.displayName, locale)
    val stateKey = schema.typeId to itemId
    var title by remember(stateKey) { mutableStateOf(initialTitle) }
    var values by remember(stateKey) { mutableStateOf(initialFields) }
    val visibleFields = schema.fields
        .filter { field -> field.visibleWhen?.isSatisfied(values) ?: true }
        .map { field -> field.resolveLabels(locale) }
    val visibleKeys = visibleFields.mapTo(mutableSetOf()) { field -> field.key }
    val visibleValues = values.filterKeys { key -> key in visibleKeys }
    val requiredSatisfied = visibleFields.all { field ->
        if (field.kind == SchemaFieldKind.BOOLEAN) return@all true
        val required = field.required || field.requiredWhen?.isSatisfied(values) == true
        !required || values[field.key].orEmpty().isNotBlank()
    }
    val requirementsSatisfied = schema.requirements.all { requirement ->
        requirement.isSatisfied(visibleValues)
    }
    val valuesValid = visibleFields.all { field ->
        isFieldValueValid(field, values[field.key].orEmpty())
    }

    Column(
        modifier = modifier.background(colors.background),
    ) {
        EditorToolbar(
            onCancel = onCancel,
            label = stringResource(
                if (itemId == null) Res.string.vault_editor_new_item else Res.string.vault_editor_edit_item,
            ),
        )
        EditorHeading(
            title = schemaTitle,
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
                label = stringResource(Res.string.vault_editor_item_name),
                value = title,
                onValueChange = { title = it },
                placeholder = schemaTitle,
            )
            visibleFields.forEach { field ->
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
            buttonText = stringResource(Res.string.vault_editor_save_button, schemaTitle),
            enabled = title.isNotBlank() && requiredSatisfied && requirementsSatisfied && valuesValid,
            onSave = {
                val fields = buildMap {
                    visibleFields.forEach { field ->
                        val raw = values[field.key] ?: if (field.kind == SchemaFieldKind.BOOLEAN) "false" else ""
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
        SchemaFieldKind.BOOLEAN -> SchemaBooleanInput(field, value, onValueChange)
        SchemaFieldKind.PHONE -> SchemaPhoneInput(field, value, onValueChange)
        SchemaFieldKind.REFERENCE -> SchemaReferenceInput(field)
        else -> SchemaTextInput(field, value, onValueChange)
    }
}

@Composable
private fun SchemaPhoneInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    var expanded by remember(field.key) { mutableStateOf(false) }
    var selectedIso by remember(field.key) {
        mutableStateOf((PhoneCountry.forE164(value) ?: PhoneCountry.default()).iso)
    }
    val selectedCountry = PhoneCountry.all.firstOrNull { country -> country.iso == selectedIso }
        ?: PhoneCountry.default()
    val localDigits = if (value.startsWith("+")) {
        value.removePrefix(selectedCountry.dialCode).filter(Char::isDigit)
    } else {
        value.filter(Char::isDigit)
    }
    Column(verticalArrangement = Arrangement.spacedBy(AsterSpacing.sm)) {
        Text(
            text = field.label,
            style = typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsterSpacing.sm),
        ) {
            Box {
                Surface(
                    onClick = { expanded = true },
                    modifier = Modifier
                        .width(150.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(AsterRadius.sm),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AsterSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AsterSpacing.xs),
                    ) {
                        Text(
                            text = "${selectedCountry.name} ${selectedCountry.dialCode}",
                            style = typography.bodyMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        ChevronRightIcon(
                            iconSize = AsterSizes.sm,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.rotate(90f),
                        )
                    }
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    PhoneCountry.all.forEach { country ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${country.name} (${country.dialCode})",
                                    style = typography.bodyMedium,
                                    color = colors.onSurface,
                                )
                            },
                            onClick = {
                                selectedIso = country.iso
                                expanded = false
                                onValueChange(
                                    if (localDigits.isEmpty()) "" else country.dialCode + localDigits,
                                )
                            },
                        )
                    }
                }
            }
            OutlinedTextField(
                value = localDigits,
                onValueChange = { input ->
                    val maxLocalDigits = 15 - selectedCountry.dialCode.count(Char::isDigit)
                    val digits = input.filter(Char::isDigit).take(maxLocalDigits)
                    onValueChange(if (digits.isEmpty()) "" else selectedCountry.dialCode + digits)
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "13800138000",
                        style = typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                    )
                },
                textStyle = typography.bodyLarge.copy(color = colors.onSurface),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(AsterRadius.sm),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    cursorColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    focusedPlaceholderColor = colors.onSurfaceVariant,
                    unfocusedPlaceholderColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun SchemaBooleanInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = value == "true",
            onCheckedChange = { checked ->
                onValueChange(if (checked) "true" else "false")
            },
        )
    }
}

@Composable
private fun SchemaReferenceInput(field: SchemaFieldDefinition) {
    EditorField(
        label = field.label,
        value = "",
        onValueChange = {},
        readOnly = true,
        placeholder = field.referenceTypeId
            ?.let { typeId -> stringResource(Res.string.vault_editor_reference_placeholder, typeId) }
            .orEmpty(),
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
    val dateFormat = field.format ?: ""
    val isDateWithFormat = field.kind == SchemaFieldKind.DATE && dateFormat.isNotEmpty()
    val dateLength = if (isDateWithFormat) dateDigitsLength(dateFormat) else 8
    val keyboardOptions = when (field.kind) {
        SchemaFieldKind.EMAIL -> KeyboardOptions(keyboardType = KeyboardType.Email)
        SchemaFieldKind.PHONE -> KeyboardOptions(keyboardType = KeyboardType.Phone)
        SchemaFieldKind.URL -> KeyboardOptions(keyboardType = KeyboardType.Uri)
        SchemaFieldKind.DATE, SchemaFieldKind.NUMBER -> KeyboardOptions(keyboardType = KeyboardType.Number)
        else -> KeyboardOptions.Default
    }
    val placeholder = when (field.kind) {
        SchemaFieldKind.EMAIL -> "name@example.com"
        SchemaFieldKind.PHONE -> "+1 555 000 0000"
        SchemaFieldKind.URL -> "https://example.com"
        SchemaFieldKind.DATE -> field.format ?: ""
        SchemaFieldKind.NUMBER -> "0"
        else -> ""
    }
    val transformation = when {
        isCardNumber -> CardNumberTransformation(revealed = revealed)
        isDateWithFormat -> DateMaskTransformation(dateFormat)
        field.protected && !revealed -> PasswordVisualTransformation()
        else -> VisualTransformation.None
    }
    val filteredChange: (String) -> Unit = { input ->
        val next = when {
            isCardNumber -> input.filter(Char::isDigit).take(field.format.orEmpty().count { it == '#' })
            field.kind == SchemaFieldKind.DATE -> input.filter(Char::isDigit).take(dateLength)
            field.kind == SchemaFieldKind.NUMBER -> input.filter(Char::isDigit)
            field.kind == SchemaFieldKind.PHONE -> input.filter { char ->
                char.isDigit() || char in "+-() "
            }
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
        4 -> stringResource(Res.string.vault_editor_strength_strong)
        3 -> stringResource(Res.string.vault_editor_strength_medium)
        2 -> stringResource(Res.string.vault_editor_strength_fair)
        else -> stringResource(Res.string.vault_editor_strength_weak)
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
                text = stringResource(Res.string.vault_editor_generate_password),
                style = typography.labelMedium,
                color = colors.onBackground,
            )
        }
    }
}

private fun SchemaFieldDefinition.resolveLabels(locale: String): SchemaFieldDefinition = copy(
    label = resolveSchemaText(label, locale),
    options = options.map { option -> option.copy(label = resolveSchemaText(option.label, locale)) },
)

private fun isFieldValueValid(
    field: SchemaFieldDefinition,
    value: String,
): Boolean {
    if (value.isBlank()) return true
    return when {
        field.kind == SchemaFieldKind.DATE && field.format != null -> {
            value.filter(Char::isDigit).length == dateDigitsLength(field.format)
        }
        field.kind == SchemaFieldKind.NUMBER -> value.all(Char::isDigit)
        field.kind == SchemaFieldKind.PHONE -> {
            value.startsWith("+") &&
                value.drop(1).all(Char::isDigit) &&
                value.drop(1).length in 3..15
        }
        else -> true
    }
}

private fun dateDigitsLength(format: String): Int = format.count { char -> char.isLetter() }

private fun formatWithDateMask(format: String, digits: String): String {
    val builder = StringBuilder()
    var digitIndex = 0
    format.forEach { token ->
        if (digitIndex >= digits.length) return@forEach
        if (token.isLetter()) {
            builder.append(digits[digitIndex])
            digitIndex += 1
        } else {
            builder.append(token)
        }
    }
    return builder.toString()
}

private fun storedFieldValue(
    field: SchemaFieldDefinition,
    raw: String,
): String = when {
    field.kind == SchemaFieldKind.DATE && field.format != null -> {
        formatWithDateMask(field.format, raw.filter(Char::isDigit))
    }
    field.kind == SchemaFieldKind.BOOLEAN -> raw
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

private class DateMaskTransformation(private val format: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        return TransformedText(
            AnnotatedString(formatWithDateMask(format, digits)),
            OffsetMapping.Identity,
        )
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
