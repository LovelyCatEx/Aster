package com.lovelycatv.aster.ui.page.main.item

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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lovelycatv.aster.db.service.DecryptedItem
import com.lovelycatv.aster.db.service.DecryptedItemField
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaDefinitionParser
import com.lovelycatv.aster.dsl.SchemaFieldDefinition
import com.lovelycatv.aster.dsl.SchemaFieldKind
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.i18n.currentI18nLocale
import com.lovelycatv.aster.i18n.resolveSchemaText
import com.lovelycatv.aster.otp.TotpCode
import com.lovelycatv.aster.otp.TotpGenerator
import com.lovelycatv.aster.otp.TotpSpec
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_action_cancel
import com.lovelycatv.aster.resources.vault_action_delete
import com.lovelycatv.aster.resources.vault_copied
import com.lovelycatv.aster.resources.vault_detail_boolean_false
import com.lovelycatv.aster.resources.vault_detail_boolean_true
import com.lovelycatv.aster.resources.vault_detail_delete_message
import com.lovelycatv.aster.resources.vault_detail_delete_title
import com.lovelycatv.aster.resources.vault_detail_edit
import com.lovelycatv.aster.resources.vault_detail_edit_button
import com.lovelycatv.aster.resources.vault_detail_empty
import com.lovelycatv.aster.resources.vault_detail_otp_label
import com.lovelycatv.aster.resources.vault_detail_otp_unavailable
import com.lovelycatv.aster.resources.vault_detail_reference_missing
import com.lovelycatv.aster.resources.vault_otp_copied
import com.lovelycatv.aster.ui.component.AsterConfirmDialog
import com.lovelycatv.aster.ui.component.AsterEmptyState
import com.lovelycatv.aster.ui.component.AsterTopAppBar
import com.lovelycatv.aster.ui.component.AsterTypeIcon
import com.lovelycatv.aster.ui.component.icon.ChevronRightIcon
import com.lovelycatv.aster.ui.component.icon.ClockIcon
import com.lovelycatv.aster.ui.component.icon.CopyIcon
import com.lovelycatv.aster.ui.component.icon.DocumentIcon
import com.lovelycatv.aster.ui.component.icon.HiddenIcon
import com.lovelycatv.aster.ui.component.icon.StarIcon
import com.lovelycatv.aster.ui.component.icon.TrashIcon
import com.lovelycatv.aster.ui.page.main.VaultItemUi
import com.lovelycatv.aster.ui.page.main.formatOtpCode
import com.lovelycatv.aster.ui.theme.AsterTheme
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemDetailScreen(
    detail: ItemDetail,
    schema: SchemaTypeDefinition,
    items: List<VaultItemUi> = emptyList(),
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onToggleFavorite: (Boolean) -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val locale = currentI18nLocale()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val copiedMessage = stringResource(Res.string.vault_otp_copied)
    val fieldCopiedMessage = stringResource(Res.string.vault_copied)
    val showCopied: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val schemaTitle = resolveSchemaText(schema.displayName, locale)
    val values = remember(detail.fields) {
        detail.fields.associate { field -> field.fieldKey to field.value }
    }
    val fields = schema.fields
        .filter { field -> field.visibleWhen?.isSatisfied(values) ?: true }
        .map { field -> field.resolveDetailLabels(locale) }
    val totpSpec = remember(detail) {
        if (detail.item.typeId == BuiltinTypeIds.TOTP) TotpSpec.fromValues(values) else null
    }
    var nowSeconds by remember { mutableStateOf(currentTimeMillis() / 1000) }
    LaunchedEffect(totpSpec) {
        if (totpSpec != null) {
            while (true) {
                nowSeconds = currentTimeMillis() / 1000
                delay(1000)
            }
        }
    }
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AsterTopAppBar(
                title = detail.item.title,
                subtitle = schemaTitle,
                titleIcon = {
                    AsterTypeIcon(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        name = schema.icon,
                        tint = colors.primary
                    )
                },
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
                    IconButton(onClick = { onToggleFavorite(!detail.item.favorite) }) {
                        StarIcon(
                            iconSize = 24.dp,
                            tint = if (detail.item.favorite) {
                                colors.primary
                            } else {
                                LocalContentColor.current
                            },
                            filled = detail.item.favorite,
                        )
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        TrashIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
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
            totpSpec?.let { spec ->
                val totp = TotpGenerator.generate(spec, nowSeconds)
                if (totp != null) {
                    OtpCodeCard(
                        spec = spec,
                        totp = totp,
                        onCopied = { showCopied(copiedMessage) },
                    )
                } else {
                    OtpUnavailableCard()
                }
            }
            DetailFieldCard(
                fields = fields,
                values = values,
                items = items,
                onCopied = { showCopied(fieldCopiedMessage) },
            )
        }
    }
    if (showDeleteDialog) {
        AsterConfirmDialog(
            title = stringResource(Res.string.vault_detail_delete_title),
            message = stringResource(Res.string.vault_detail_delete_message, detail.item.title),
            confirmLabel = stringResource(Res.string.vault_action_delete),
            dismissLabel = stringResource(Res.string.vault_action_cancel),
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun OtpCodeCard(
    spec: TotpSpec,
    totp: TotpCode,
    onCopied: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val clipboard = LocalClipboardManager.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(Res.string.vault_detail_otp_label),
                style = typography.labelMedium,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = formatOtpCode(totp.code),
                    style = typography.displaySmall,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${totp.remainingSeconds}s",
                    style = typography.labelLarge,
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(totp.code))
                        onCopied()
                    },
                ) {
                    CopyIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
            }
            LinearProgressIndicator(
                progress = { totp.remainingSeconds.toFloat() / spec.period.coerceAtLeast(1) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun OtpUnavailableCard() {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.errorContainer,
            contentColor = colors.onErrorContainer,
        ),
    ) {
        Text(
            text = stringResource(Res.string.vault_detail_otp_unavailable),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Composable
private fun DetailFieldCard(
    fields: List<SchemaFieldDefinition>,
    values: Map<String, String>,
    items: List<VaultItemUi>,
    onCopied: () -> Unit,
) {
    val visibleRows = fields.filter { field -> values[field.key]?.isNotBlank() == true }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        if (visibleRows.isEmpty()) {
            AsterEmptyState(
                title = stringResource(Res.string.vault_detail_empty),
                icon = {
                    DocumentIcon(
                        iconSize = 48.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Column {
                visibleRows.forEachIndexed { index, field ->
                    DetailFieldRow(
                        field = field,
                        value = values[field.key].orEmpty(),
                        items = items,
                        onCopied = onCopied,
                    )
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
    items: List<VaultItemUi>,
    onCopied: () -> Unit,
) {
    if (field.kind == SchemaFieldKind.REFERENCE) {
        ReferenceFieldRow(
            field = field,
            referenced = items.firstOrNull { item -> item.id == value.toLongOrNull() },
            onCopied = onCopied,
        )
        return
    }
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val clipboard = LocalClipboardManager.current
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
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        overlineContent = {
            Text(
                text = field.label,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        },
        headlineContent = {
            Text(text = displayValue, style = typography.bodyLarge)
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (field.protected) {
                    IconButton(onClick = { revealed = !revealed }) {
                        HiddenIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                    }
                }
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(if (field.protected) value else displayValue))
                        onCopied()
                    },
                ) {
                    CopyIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
            }
        },
    )
}

@Composable
private fun ReferenceFieldRow(
    field: SchemaFieldDefinition,
    referenced: VaultItemUi?,
    onCopied: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val clipboard = LocalClipboardManager.current
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        overlineContent = {
            Text(
                text = field.label,
                style = typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        },
        headlineContent = {
            if (referenced == null) {
                Text(
                    text = stringResource(Res.string.vault_detail_reference_missing),
                    style = typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
            } else {
                Text(text = referenced.title, style = typography.bodyLarge)
            }
        },
        supportingContent = if (referenced == null) {
            null
        } else {
            {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (referenced.subtitle.isNotBlank()) {
                        Text(
                            text = referenced.subtitle,
                            style = typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (referenced.otpCode != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = referenced.otpCode,
                                style = typography.titleMedium,
                                color = colors.primary,
                            )
                            ClockIcon(iconSize = 16.dp, tint = colors.onSurfaceVariant)
                            Text(
                                text = referenced.otpSeconds.orEmpty(),
                                style = typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        },
        trailingContent = if (referenced?.otpCode == null) {
            null
        } else {
            {
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(referenced.otpCode.filter { it.isDigit() }))
                        onCopied()
                    },
                ) {
                    CopyIcon(iconSize = 24.dp, tint = LocalContentColor.current)
                }
            }
        },
    )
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
    val detail = remember {
        ItemDetail(
            item = DecryptedItem(
                id = 1L,
                vaultId = 1L,
                typeId = BuiltinTypeIds.LOGIN,
                folderId = 0,
                typeVersion = 1,
                title = "Personal email",
                favorite = false,
                sortOrder = 0,
                createdAt = 1L,
                updatedAt = 2L,
            ),
            fields = listOf(
                DecryptedItemField(
                    id = 1L,
                    itemId = 1L,
                    groupKey = "",
                    groupIndex = 0,
                    fieldKey = "username",
                    value = "alex@example.com",
                ),
                DecryptedItemField(
                    id = 2L,
                    itemId = 1L,
                    groupKey = "",
                    groupIndex = 0,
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
