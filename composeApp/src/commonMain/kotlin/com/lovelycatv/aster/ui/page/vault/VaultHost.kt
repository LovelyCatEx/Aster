package com.lovelycatv.aster.ui.page.vault

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

@Composable
internal fun rememberVaultHomeState(
    vaultService: VaultService,
    itemService: ItemService,
): VaultHomeUiState {
    var state by remember {
        mutableStateOf(
            VaultHomeUiState(
                vaultId = "",
                vaultName = "",
                totalCount = 0,
                categories = emptyList(),
                items = emptyList(),
            ),
        )
    }
    LaunchedEffect(vaultService, itemService) {
        val vault = vaultService.ensureDefaultVault(currentTimeMillis())
        itemService.observeItemDetails(vault.id).collect { details ->
            state = VaultHomeUiMapper.map(vault.id, vault.name, details)
        }
    }
    return state
}

internal object VaultHomeUiMapper {
    private val categoryDefs = listOf(
        "All" to null,
        "Logins" to BuiltinTypeIds.LOGIN,
        "Codes" to BuiltinTypeIds.TOTP,
        "Cards" to BuiltinTypeIds.BANK_CARD,
    )

    fun map(vaultId: String, vaultName: String, details: List<ItemDetail>): VaultHomeUiState =
        VaultHomeUiState(
            vaultId = vaultId,
            vaultName = vaultName,
            totalCount = details.size,
            categories = categoryDefs.mapIndexed { index, (label, typeId) ->
                val count = if (typeId == null) {
                    details.size
                } else {
                    details.count { it.item.typeId == typeId }
                }
                VaultCategoryUi(label = label, count = count, typeId = typeId)
            },
            items = details.map { detail ->
                VaultItemUi(
                    title = detail.item.title,
                    subtitle = formatSubtitle(detail),
                    typeId = detail.item.typeId,
                )
            },
        )

    private fun formatSubtitle(detail: ItemDetail): String {
        val fields = detail.fields.associate { it.fieldKey to it.value }
        return when (detail.item.typeId) {
            BuiltinTypeIds.LOGIN -> listOf("username", "email", "phone")
                .firstNotNullOfOrNull { key -> fields[key]?.takeIf { it.isNotBlank() } }
                .orEmpty()

            BuiltinTypeIds.BANK_CARD -> formatBankCard(fields)
            BuiltinTypeIds.TOTP -> listOf("issuer", "account")
                .mapNotNull { key -> fields[key]?.takeIf { it.isNotBlank() } }
                .joinToString(" · ")
                .ifBlank { "One-time password" }

            else -> fields.values.firstOrNull { it.isNotBlank() }.orEmpty()
        }
    }

    private fun formatBankCard(fields: Map<String, String>): String {
        val network = fields["network"]?.takeIf { it.isNotBlank() }?.let(::networkLabel)
        val last4 = fields["card_number"]
            ?.filter { it.isDigit() }
            ?.takeLast(4)
            ?.takeIf { it.length == 4 }
        return when {
            network != null && last4 != null -> "$network  ••••  $last4"
            last4 != null -> "••••  $last4"
            network != null -> network
            else -> ""
        }
    }

    private fun networkLabel(value: String): String = when (value) {
        "unionpay" -> "银联"
        "visa" -> "Visa"
        "mastercard" -> "Mastercard"
        "other" -> "其他"
        else -> value
    }
}

@Composable
internal fun VaultHost(
    vaultService: VaultService,
    itemService: ItemService,
    modifier: Modifier = Modifier,
) {
    val homeState = rememberVaultHomeState(vaultService, itemService)
    var showAddSheet by remember { mutableStateOf(false) }
    var editingTypeId by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    when (editingTypeId) {
        BuiltinTypeIds.LOGIN -> LoginEditorScreen(
            vaultName = homeState.vaultName,
            onCancel = { editingTypeId = null },
            onSave = { title, fields ->
                scope.launch {
                    itemService.createItem(
                        vaultId = homeState.vaultId,
                        typeId = BuiltinTypeIds.LOGIN,
                        title = title,
                        fields = fields,
                        now = currentTimeMillis(),
                    )
                    editingTypeId = null
                }
            },
            modifier = modifier,
        )

        BuiltinTypeIds.BANK_CARD -> BankCardEditorScreen(
            vaultName = homeState.vaultName,
            onCancel = { editingTypeId = null },
            onSave = { title, fields ->
                scope.launch {
                    itemService.createItem(
                        vaultId = homeState.vaultId,
                        typeId = BuiltinTypeIds.BANK_CARD,
                        title = title,
                        fields = fields,
                        now = currentTimeMillis(),
                    )
                    editingTypeId = null
                }
            },
            modifier = modifier,
        )

        else -> Box(modifier = modifier.fillMaxSize()) {
            VaultScreen(
                state = homeState,
                onAddClick = { showAddSheet = true },
                modifier = Modifier.fillMaxSize(),
            )
            if (showAddSheet) {
                AddItemSheet(
                    onDismiss = { showAddSheet = false },
                    onSelectType = { typeId ->
                        showAddSheet = false
                        if (typeId == BuiltinTypeIds.LOGIN || typeId == BuiltinTypeIds.BANK_CARD) {
                            editingTypeId = typeId
                        }
                    },
                )
            }
        }
    }
}
