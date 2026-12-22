package com.lovelycatv.aster.ui.page.vault

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

@Serializable
internal data object VaultRoute : NavKey

@Serializable
internal data class EditorRoute(val typeId: String) : NavKey

private val vaultNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(VaultRoute::class)
            subclass(EditorRoute::class)
        }
    }
}

@Composable
internal fun rememberVaultHomeState(
    vaultService: VaultService,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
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
    LaunchedEffect(vaultService, itemService, typeDefinitionService) {
        val vault = vaultService.ensureDefaultVault(currentTimeMillis())
        // 先取类型定义再订阅条目，避免分类 chip 在首帧缺项
        val definitions = typeDefinitionService.listDefinitions()
        itemService.observeItemDetails(vault.id).collect { details ->
            state = VaultHomeUiMapper.map(vault.id, vault.name, details, definitions)
        }
    }
    return state
}

private const val ALL_CATEGORY_LABEL = "All"

internal object VaultHomeUiMapper {
    fun map(
        vaultId: String,
        vaultName: String,
        details: List<ItemDetail>,
        definitions: List<SchemaTypeDefinition>,
    ): VaultHomeUiState =
        VaultHomeUiState(
            vaultId = vaultId,
            vaultName = vaultName,
            totalCount = details.size,
            categories = buildList {
                add(VaultCategoryUi(label = ALL_CATEGORY_LABEL, count = details.size, typeId = null))
                definitions.forEach { definition ->
                    add(
                        VaultCategoryUi(
                            label = definition.displayName,
                            count = details.count { it.item.typeId == definition.typeId },
                            typeId = definition.typeId,
                        ),
                    )
                }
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
    typeDefinitionService: TypeDefinitionService,
    modifier: Modifier = Modifier,
) {
    val homeState = rememberVaultHomeState(vaultService, itemService, typeDefinitionService)
    var showAddSheet by remember { mutableStateOf(false) }
    var typeDefinitions by remember(typeDefinitionService) {
        mutableStateOf(emptyList<SchemaTypeDefinition>())
    }
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(
        configuration = vaultNavConfiguration,
        VaultRoute,
    )
    LaunchedEffect(typeDefinitionService) {
        typeDefinitions = typeDefinitionService.listDefinitions()
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        popTransitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        entryProvider = entryProvider<NavKey> {
            entry<VaultRoute> {
                Box(modifier = Modifier.fillMaxSize()) {
                    VaultScreen(
                        state = homeState,
                        onAddClick = { showAddSheet = true },
                        modifier = Modifier.fillMaxSize(),
                    )
                    if (showAddSheet) {
                        AddItemSheet(
                            types = typeDefinitions,
                            onDismiss = { showAddSheet = false },
                            onSelectType = { typeId ->
                                showAddSheet = false
                                backStack.add(EditorRoute(typeId))
                            },
                        )
                    }
                }
            }

            entry<EditorRoute> { route ->
                val schema = rememberSchemaDefinition(typeDefinitionService, route.typeId)
                if (schema == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    SchemaEditorScreen(
                        schema = schema,
                        vaultName = homeState.vaultName,
                        onCancel = { backStack.removeLastOrNull() },
                        onSave = { title, fields ->
                            scope.launch {
                                itemService.createItem(
                                    vaultId = homeState.vaultId,
                                    typeId = route.typeId,
                                    title = title,
                                    fields = fields,
                                    now = currentTimeMillis(),
                                )
                                backStack.removeLastOrNull()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        },
    )
}

@Composable
private fun rememberSchemaDefinition(
    typeDefinitionService: TypeDefinitionService,
    typeId: String,
): SchemaTypeDefinition? {
    var definition by remember(typeDefinitionService, typeId) {
        mutableStateOf<SchemaTypeDefinition?>(null)
    }
    LaunchedEffect(typeDefinitionService, typeId) {
        definition = typeDefinitionService.getDefinition(typeId)
    }
    return definition
}
