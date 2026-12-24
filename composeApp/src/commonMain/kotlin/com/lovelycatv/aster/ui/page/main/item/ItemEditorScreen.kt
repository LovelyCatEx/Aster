package com.lovelycatv.aster.ui.page.main.item

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.lovelycatv.aster.otp.OtpAuthUriParser
import com.lovelycatv.aster.otp.TotpAlgorithm
import com.lovelycatv.aster.otp.TotpSecret
import com.lovelycatv.aster.otp.TotpSpec
import com.lovelycatv.aster.generator.PasswordCharset
import com.lovelycatv.aster.generator.PasswordGenerator
import com.lovelycatv.aster.generator.PasswordSpec
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_editor_edit_item
import com.lovelycatv.aster.resources.vault_editor_email_invalid
import com.lovelycatv.aster.resources.vault_editor_generate_password
import com.lovelycatv.aster.resources.vault_editor_item_name
import com.lovelycatv.aster.resources.vault_editor_new_item
import com.lovelycatv.aster.resources.vault_editor_reference_empty
import com.lovelycatv.aster.resources.vault_editor_reference_placeholder
import com.lovelycatv.aster.resources.vault_editor_save
import com.lovelycatv.aster.resources.vault_editor_save_button
import com.lovelycatv.aster.resources.vault_editor_strength_fair
import com.lovelycatv.aster.resources.vault_editor_strength_medium
import com.lovelycatv.aster.resources.vault_editor_strength_strong
import com.lovelycatv.aster.resources.vault_editor_strength_weak
import com.lovelycatv.aster.resources.vault_editor_totp_secret_invalid
import com.lovelycatv.aster.resources.vault_folder_root
import com.lovelycatv.aster.resources.vault_otp_copied
import com.lovelycatv.aster.resources.vault_scanner_invalid_code
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.component.QrScannerDialog
import com.lovelycatv.aster.ui.component.isQrScannerSupported
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.GlobeIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.KeyIcon
import com.lovelycatv.aster.ui.component.icon.LockIcon
import com.lovelycatv.aster.ui.component.icon.MailIcon
import com.lovelycatv.aster.ui.component.icon.PersonIcon
import com.lovelycatv.aster.ui.component.icon.QrCodeIcon
import com.lovelycatv.aster.ui.component.icon.RefreshIcon
import com.lovelycatv.aster.ui.component.icon.ScanIcon
import com.lovelycatv.aster.ui.component.icon.VisibleIcon
import com.lovelycatv.aster.ui.page.main.VaultItemCardList
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.folder.FolderPickerSheet
import com.lovelycatv.aster.ui.page.main.previewVaultHomeState
import com.lovelycatv.aster.ui.theme.AsterTheme
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemEditorScreen(
    schema: SchemaTypeDefinition,
    vaultName: String,
    onCancel: () -> Unit,
    onSave: (title: String, fields: Map<String, String>, folderId: Long) -> Unit,
    modifier: Modifier = Modifier,
    referenceItems: List<VaultItemUi> = emptyList(),
    folders: List<VaultItemUi> = emptyList(),
    itemId: Long? = null,
    initialTitle: String = "",
    initialFields: Map<String, String> = emptyMap(),
    initialFolderId: Long = 0,
) {
    val locale = currentI18nLocale()
    val schemaTitle = resolveSchemaText(schema.displayName, locale)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val otpCopiedMessage = stringResource(Res.string.vault_otp_copied)
    val invalidQrMessage = stringResource(Res.string.vault_scanner_invalid_code)
    val scannerSupported = remember { isQrScannerSupported() }
    var showScanner by remember { mutableStateOf(false) }
    val stateKey = schema.typeId to itemId
    var title by remember(stateKey) { mutableStateOf(initialTitle) }
    var values by remember(stateKey) {
        mutableStateOf(applyTotpDefaults(schema.typeId, initialFields))
    }
    var pickerField by remember { mutableStateOf<SchemaFieldDefinition?>(null) }
    var folderId by remember(stateKey) { mutableStateOf(initialFolderId) }
    var folderPickerVisible by remember { mutableStateOf(false) }
    val visibleFields = schema.fields
        .filter { field -> field.visibleWhen?.isSatisfied(values) ?: true }
        .map { field -> field.resolveLabels(locale) }
    val visibleKeys = visibleFields.mapTo(mutableSetOf()) { field -> field.key }
    val visibleValues = values.filterKeys { key -> key in visibleKeys }
    val requiredSatisfied = visibleFields.all { field ->
        if (field.kind == SchemaFieldKind.BOOLEAN) return@all true
        !field.isRequired(values) || values[field.key].orEmpty().isNotBlank()
    }
    val requirementsSatisfied = schema.requirements.all { requirement ->
        requirement.isSatisfied(visibleValues)
    }
    val valuesValid = visibleFields.all { field ->
        isFieldValueValid(field, values[field.key].orEmpty())
    }
    val totpSecret = values["secret"].orEmpty()
    val totpSecretInvalid = schema.typeId == BuiltinTypeIds.TOTP &&
        totpSecret.isNotBlank() &&
        !TotpSecret.isValid(totpSecret)
    val totpSecretError = if (totpSecretInvalid) {
        stringResource(Res.string.vault_editor_totp_secret_invalid)
    } else {
        null
    }
    val emailInvalidMessage = stringResource(Res.string.vault_editor_email_invalid)

    // 顶栏与底栏保存共用的启用条件与提交动作
    val canSave = title.isNotBlank() && requiredSatisfied && requirementsSatisfied &&
        valuesValid && !totpSecretInvalid
    val submit: () -> Unit = {
        val fields = buildMap {
            visibleFields.forEach { field ->
                val raw = values[field.key] ?: if (field.kind == SchemaFieldKind.BOOLEAN) "false" else ""
                if (raw.isBlank()) return@forEach
                val stored = storedFieldValue(field, raw)
                if (stored.isNotBlank()) put(field.key, stored)
            }
        }
        onSave(title.trim(), fields, folderId)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AsterTopAppBar(
                title = title.ifBlank {
                    stringResource(
                        if (itemId == null) Res.string.vault_editor_new_item else Res.string.vault_editor_edit_item,
                    )
                },
                subtitle = schemaTitle,
                titleIcon = {
                    AsterTypeIcon(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        name = schema.icon,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        ChevronRightIcon(
                            iconSize = 24.dp,
                            tint = LocalContentColor.current,
                            modifier = Modifier.rotate(180f),
                        )
                    }
                },
                actions = {
                    TextButton(onClick = submit, enabled = canSave) {
                        Text(text = stringResource(Res.string.vault_editor_save))
                    }
                },
            )
        },
        bottomBar = {
            EditorSaveActions(
                buttonText = stringResource(Res.string.vault_editor_save_button, schemaTitle),
                enabled = canSave,
                onSave = submit,
            )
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
            EditorVaultDestination(vaultName = vaultName)
            EditorFolderDestination(
                folderName = folders.firstOrNull { folder -> folder.id == folderId }?.title
                    ?: stringResource(Res.string.vault_folder_root),
                onClick = { folderPickerVisible = true },
            )
            EditorField(
                label = stringResource(Res.string.vault_editor_item_name),
                value = title,
                onValueChange = { title = it },
                placeholder = schemaTitle,
                leading = {
                    AsterTypeIcon(
                        name = schema.icon,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            visibleFields.forEach { field ->
                key(field.key) {
                    val referenceTitle = referenceItems
                        .firstOrNull { item -> item.id == values[field.key]?.toLongOrNull() }
                        ?.title
                    val isTotpSecret = schema.typeId == BuiltinTypeIds.TOTP && field.key == "secret"
                    SchemaFieldInput(
                        field = if (field.isRequired(values)) {
                            field.copy(label = "${field.label} *")
                        } else {
                            field
                        },
                        value = values[field.key].orEmpty(),
                        onValueChange = { value ->
                            values = applyFieldValue(schema.typeId, field.key, value, values)
                        },
                        error = when {
                            isTotpSecret -> totpSecretError
                            field.kind == SchemaFieldKind.EMAIL &&
                                !isFieldValueValid(field, values[field.key].orEmpty()) -> emailInvalidMessage

                            else -> null
                        },
                        referenceTitle = referenceTitle,
                        leading = fieldLeadingIcon(
                            field = field,
                            isTotpSecret = isTotpSecret,
                        ),
                        onPickReference = { pickerField = field },
                        onScanQr = if (scannerSupported && isTotpSecret) {
                            { showScanner = true }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }
    pickerField?.let { field ->
        ReferencePickerDialog(
            field = field,
            items = referenceItems.filter { item -> item.typeId == field.referenceTypeId },
            onDismiss = { pickerField = null },
            onSelect = { item ->
                values = values + (field.key to item.id.toString())
                pickerField = null
            },
            onOtpCopied = {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(otpCopiedMessage)
                }
            },
        )
    }
    if (folderPickerVisible) {
        FolderPickerSheet(
            folders = folders,
            selectedFolderId = folderId,
            onDismiss = { folderPickerVisible = false },
            onSelect = { selected ->
                folderId = selected
                folderPickerVisible = false
            },
        )
    }
    if (showScanner) {
        QrScannerDialog(
            onDismiss = { showScanner = false },
            onScanned = { raw ->
                showScanner = false
                if (OtpAuthUriParser.parse(raw) == null) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(invalidQrMessage)
                    }
                } else {
                    values = applyFieldValue(schema.typeId, "secret", raw, values)
                }
            },
        )
    }
}

@Composable
private fun SchemaFieldInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    referenceTitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    onPickReference: () -> Unit = {},
    onScanQr: (() -> Unit)? = null,
) {
    when (field.kind) {
        SchemaFieldKind.ENUM -> SchemaEnumInput(field, value, onValueChange)
        SchemaFieldKind.BOOLEAN -> SchemaBooleanInput(field, value, onValueChange)
        SchemaFieldKind.PHONE -> SchemaPhoneInput(field, value, onValueChange)
        SchemaFieldKind.REFERENCE -> SchemaReferenceInput(field, referenceTitle, leading, onPickReference)
        else -> SchemaTextInput(field, value, onValueChange, error, leading, onScanQr)
    }
}

// 字段行前图标按受保护状态与字段类型选定，未区分到的类型回退到身份图标
@Composable
private fun fieldLeadingIcon(
    field: SchemaFieldDefinition,
    isTotpSecret: Boolean,
): @Composable () -> Unit {
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    return when {
        field.protected -> {
            { LockIcon(iconSize = 24.dp, tint = tint) }
        }

        isTotpSecret -> {
            { QrCodeIcon(iconSize = 24.dp, tint = tint) }
        }

        field.kind == SchemaFieldKind.URL -> {
            { GlobeIcon(iconSize = 24.dp, tint = tint) }
        }

        field.kind == SchemaFieldKind.EMAIL -> {
            { MailIcon(iconSize = 24.dp, tint = tint) }
        }

        field.kind == SchemaFieldKind.MULTILINE || field.kind == SchemaFieldKind.NUMBER -> {
            { DocumentIcon(iconSize = 24.dp, tint = tint) }
        }

        field.kind == SchemaFieldKind.DATE -> {
            { ClockIcon(iconSize = 24.dp, tint = tint) }
        }

        field.kind == SchemaFieldKind.REFERENCE -> {
            { KeyIcon(iconSize = 24.dp, tint = tint) }
        }

        else -> {
            { PersonIcon(iconSize = 24.dp, tint = tint) }
        }
    }
}

@Composable
private fun SchemaPhoneInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
) {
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    shape = MaterialTheme.shapes.large,
                    border = null,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                ) {
                    Text(
                        text = "${selectedCountry.name} ${selectedCountry.dialCode}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ChevronRightIcon(
                        iconSize = 24.dp,
                        tint = LocalContentColor.current,
                        modifier = Modifier.rotate(90f),
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    PhoneCountry.all.forEach { country ->
                        DropdownMenuItem(
                            text = { Text(text = "${country.name} (${country.dialCode})") },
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
            TextField(
                value = localDigits,
                onValueChange = { input ->
                    val maxLocalDigits = 15 - selectedCountry.dialCode.count(Char::isDigit)
                    val digits = input.filter(Char::isDigit).take(maxLocalDigits)
                    onValueChange(if (digits.isEmpty()) "" else selectedCountry.dialCode + digits)
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text(text = "13800138000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = MaterialTheme.shapes.large,
                colors = editorFieldColors(),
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.bodyLarge,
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
private fun SchemaReferenceInput(
    field: SchemaFieldDefinition,
    selectedTitle: String?,
    leading: (@Composable () -> Unit)?,
    onPick: () -> Unit,
) {
    EditorField(
        label = field.label,
        value = selectedTitle.orEmpty(),
        onValueChange = {},
        placeholder = field.referenceTypeId
            ?.let { typeId -> stringResource(Res.string.vault_editor_reference_placeholder, typeId) }
            .orEmpty(),
        readOnly = true,
        leading = leading,
        trailing = {
            IconButton(onClick = onPick) {
                ChevronRightIcon(iconSize = 24.dp, tint = LocalContentColor.current)
            }
        },
    )
}

@Composable
private fun ReferencePickerDialog(
    field: SchemaFieldDefinition,
    items: List<VaultItemUi>,
    onDismiss: () -> Unit,
    onSelect: (VaultItemUi) -> Unit,
    onOtpCopied: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    Res.string.vault_editor_reference_placeholder,
                    field.referenceTypeId.orEmpty(),
                ),
            )
        },
        text = {
            if (items.isEmpty()) {
                AsterEmptyState(
                    title = stringResource(Res.string.vault_editor_reference_empty),
                    icon = {
                        DocumentIcon(
                            iconSize = 48.dp,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            } else {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    VaultItemCardList(
                        items = items,
                        onItemClick = { id ->
                            items.firstOrNull { item -> item.id == id }?.let(onSelect)
                        },
                        onOtpCopied = onOtpCopied,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(Res.string.vault_action_cancel))
            }
        },
    )
}

@Composable
private fun SchemaTextInput(
    field: SchemaFieldDefinition,
    value: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    leading: (@Composable () -> Unit)? = null,
    onScanQr: (() -> Unit)? = null,
) {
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
            isCardNumber -> input.filter(Char::isDigit).take(CARD_NUMBER_MAX_DIGITS)
            field.kind == SchemaFieldKind.DATE -> input.filter(Char::isDigit).take(dateLength)
            field.kind == SchemaFieldKind.NUMBER -> input.filter(Char::isDigit)
            field.kind == SchemaFieldKind.PHONE -> input.filter { char ->
                char.isDigit() || char in "+-() "
            }

            else -> input
        }
        onValueChange(next)
    }
    val trailing: (@Composable () -> Unit)? = if (field.protected || onScanQr != null) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onScanQr != null) {
                    IconButton(onClick = onScanQr) {
                        ScanIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
                }
                if (field.protected) {
                    IconButton(onClick = { revealed = !revealed }) {
                        if (revealed) {
                            HiddenIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                        } else {
                            VisibleIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                        }
                    }
                }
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
            leading = leading,
            trailing = trailing,
            error = error,
        )
    }

    if (field.protected && field.generator?.name == "password") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fieldContent()
            PasswordStrengthRow(
                password = value,
                onGenerate = {
                    onValueChange(
                        PasswordGenerator.generate(
                            PasswordSpec(
                                charsets = PasswordCharset.entries.toSet(),
                                length = field.generator?.length ?: 20,
                                excludeAmbiguous = true,
                            ),
                        )?.value.orEmpty(),
                    )
                },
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = field.label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            field.options.forEach { option ->
                FilterChip(
                    selected = value == option.value,
                    onClick = { onValueChange(option.value) },
                    label = { Text(text = option.label) },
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
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .size(width = 12.dp, height = 4.dp)
                        .background(
                            color = if (index < strength) colors.primary else colors.outlineVariant,
                            shape = MaterialTheme.shapes.extraSmall,
                        ),
                )
            }
        }
        Text(
            text = strengthLabel,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.weight(1f))
        TextButton(onClick = onGenerate) {
            RefreshIcon(iconSize = 24.dp, tint = LocalContentColor.current)
            Spacer(modifier = Modifier.size(4.dp))
            Text(text = stringResource(Res.string.vault_editor_generate_password))
        }
    }
}

// 验证器条目新建时预置算法、位数与周期，与 TotpSpec 默认值一致
private fun applyTotpDefaults(
    typeId: String,
    values: Map<String, String>,
): Map<String, String> {
    if (typeId != BuiltinTypeIds.TOTP) return values
    return buildMap {
        putAll(values)
        if (values["algorithm"].isNullOrBlank()) put("algorithm", TotpAlgorithm.SHA1.name.lowercase())
        if (values["digits"].isNullOrBlank()) put("digits", TotpSpec.DEFAULT_DIGITS.toString())
        if (values["period"].isNullOrBlank()) put("period", TotpSpec.DEFAULT_PERIOD.toString())
    }
}

// 粘贴 otpauth:// URI 时解析并回填关联字段，其余输入按原值写入
private fun applyFieldValue(
    typeId: String,
    fieldKey: String,
    value: String,
    values: Map<String, String>,
): Map<String, String> {
    if (typeId != BuiltinTypeIds.TOTP || fieldKey != "secret") return values + (fieldKey to value)
    val uri = OtpAuthUriParser.parse(value) ?: return values + (fieldKey to value)
    return buildMap {
        putAll(values)
        put("secret", uri.secret)
        uri.issuer?.let { put("issuer", it) }
        uri.account?.let { put("account", it) }
        uri.algorithm?.let { put("algorithm", it) }
        uri.digits?.let { put("digits", it.toString()) }
        uri.period?.let { put("period", it.toString()) }
    }
}

private fun SchemaFieldDefinition.isRequired(values: Map<String, String>): Boolean =
    required || requiredWhen?.isSatisfied(values) == true

private fun SchemaFieldDefinition.resolveLabels(locale: String): SchemaFieldDefinition = copy(
    label = resolveSchemaText(label, locale),
    options = options.map { option -> option.copy(label = resolveSchemaText(option.label, locale)) },
)

private fun isFieldValueValid(
    field: SchemaFieldDefinition,
    value: String,
): Boolean {
    if (value.isBlank()) return true
    val dateFormat = field.format
    return when {
        field.kind == SchemaFieldKind.DATE && dateFormat != null -> {
            value.filter(Char::isDigit).length == dateDigitsLength(dateFormat)
        }

        field.kind == SchemaFieldKind.NUMBER -> value.all(Char::isDigit)
        field.kind == SchemaFieldKind.EMAIL -> EMAIL_PATTERN.matches(value.trim())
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
): String {
    val dateFormat = field.format
    return when {
        field.kind == SchemaFieldKind.DATE && dateFormat != null -> {
            formatWithDateMask(dateFormat, raw.filter(Char::isDigit))
        }

        field.kind == SchemaFieldKind.BOOLEAN -> raw
        field.protected -> raw
        else -> raw.trim()
    }
}

// 支付卡号长度上限为 19 位（ISO/IEC 7812），展示按 4 位分组由 CardNumberTransformation 生成
private const val CARD_NUMBER_MAX_DIGITS = 19

// 邮箱只校验常见写法：单层 @、域名带点、无空白字符
private val EMAIL_PATTERN = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

private class CardNumberTransformation(private val revealed: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val groups = digits.chunked(4)
        val builder = StringBuilder()
        val valuePositions = mutableListOf<Int>()
        groups.forEachIndexed { index, group ->
            if (index > 0) builder.append("  ")
            val shownGroup = if (revealed || index == groups.lastIndex) group else "•".repeat(group.length)
            shownGroup.forEach { char ->
                valuePositions.add(builder.length)
                builder.append(char)
            }
        }
        val shown = builder.toString()
        return TransformedText(
            AnnotatedString(shown),
            MaskOffsetMapping(text.text, valuePositions, shown.length),
        )
    }
}

private class DateMaskTransformation(private val format: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter(Char::isDigit)
        val builder = StringBuilder()
        val valuePositions = mutableListOf<Int>()
        var digitIndex = 0
        format.forEach { token ->
            if (digitIndex >= digits.length) return@forEach
            if (token.isLetter()) {
                valuePositions.add(builder.length)
                builder.append(digits[digitIndex])
                digitIndex += 1
            } else {
                builder.append(token)
            }
        }
        val shown = builder.toString()
        return TransformedText(
            AnnotatedString(shown),
            MaskOffsetMapping(text.text, valuePositions, shown.length),
        )
    }
}

// 掩码文本的光标映射：按数字位序号在原文与展示文本之间换算，保证返回值不超出两侧长度
private class MaskOffsetMapping(
    private val original: String,
    private val valuePositions: List<Int>,
    private val transformedLength: Int,
) : OffsetMapping {
    private val digitOriginalOffsets: List<Int> = buildList {
        original.forEachIndexed { index, char ->
            if (char.isDigit()) add(index + 1)
        }
    }

    override fun originalToTransformed(offset: Int): Int {
        val clamped = offset.coerceIn(0, original.length)
        val digits = original.take(clamped).count { char -> char.isDigit() }
        if (digits == 0) return 0
        val position = valuePositions.getOrNull(digits - 1) ?: return transformedLength
        return (position + 1).coerceIn(0, transformedLength)
    }

    override fun transformedToOriginal(offset: Int): Int {
        val clamped = offset.coerceIn(0, transformedLength)
        val slots = valuePositions.count { position -> position < clamped }
        if (slots == 0) return 0
        return digitOriginalOffsets.getOrNull(slots - 1) ?: original.length
    }
}

@Preview
@Composable
private fun ItemEditorScreenPreview() {
    val schema = remember {
        SchemaDefinitionParser.parse(
            """
            type(typeId = "aster.login", label = "登录凭证", icon = icon("key")) version 1 {
                field(key = "username", type = text(), label = "用户名") { required() };
                field(key = "email", type = email(), label = "邮箱");
                field(key = "password", type = text(), label = "密码") {
                    protected();
                    required();
                    generator(password(length = 20))
                };
                field(key = "notes", type = multiline(), label = "备注")
            }
            """.trimIndent(),
        )
    }
    AsterTheme {
        ItemEditorScreen(
            schema = schema,
            vaultName = previewVaultHomeState.vaultName,
            onCancel = {},
            onSave = { _, _, _ -> },
        )
    }
}
