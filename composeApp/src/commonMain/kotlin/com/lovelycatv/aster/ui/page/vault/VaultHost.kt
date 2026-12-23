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
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.otp.TotpCode
import com.lovelycatv.aster.otp.TotpGenerator
import com.lovelycatv.aster.otp.TotpSpec
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_host_category_all
import com.lovelycatv.aster.resources.vault_host_network_other
import com.lovelycatv.aster.resources.vault_host_network_unionpay
import com.lovelycatv.aster.resources.vault_host_one_time_password
import com.lovelycatv.aster.resources.vault_password_wrong
import com.lovelycatv.aster.resources.vault_unlock_action
import com.lovelycatv.aster.resources.vault_unlock_title
import com.lovelycatv.aster.resources.vault_unlocking_progress
import com.lovelycatv.aster.util.Debouncer
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.jetbrains.compose.resources.stringResource

@Serializable
internal data object VaultRoute : NavKey

@Serializable
internal data object VaultManageRoute : NavKey

@Serializable
internal data class DetailRoute(val itemId: String) : NavKey

@Serializable
internal data class EditorRoute(val typeId: String, val itemId: String? = null) : NavKey

private val vaultNavConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(VaultRoute::class)
            subclass(VaultManageRoute::class)
            subclass(DetailRoute::class)
            subclass(EditorRoute::class)
        }
    }
}

@Composable
internal fun rememberVaultHomeState(
    vaultService: VaultService,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    selectedVaultId: String? = null,
): VaultHomeUiState {
    var vaultId by remember { mutableStateOf("") }
    var vaultEntities by remember { mutableStateOf(emptyList<VaultEntity>()) }
    var vaultSummaries by remember { mutableStateOf(emptyList<VaultSummaryUi>()) }
    var definitions by remember { mutableStateOf(emptyList<SchemaTypeDefinition>()) }
    var details by remember { mutableStateOf(emptyList<ItemDetail>()) }
    var nowSeconds by remember { mutableStateOf(currentTimeMillis() / 1000) }
    LaunchedEffect(typeDefinitionService) {
        // 类型定义先于条目加载，避免分类 chip 在首帧缺项
        definitions = typeDefinitionService.listDefinitions()
    }
    LaunchedEffect(vaultService) {
        vaultService.observeVaults().collect { entities -> vaultEntities = entities }
    }
    LaunchedEffect(vaultService, selectedVaultId, vaultEntities) {
        // 选择变化或库集合变化后重新解析当前库，当前库被删除时由服务回落到剩余库
        vaultId = vaultService.currentVault()?.id.orEmpty()
    }
    LaunchedEffect(itemService, vaultId) {
        if (vaultId.isEmpty()) return@LaunchedEffect
        details = emptyList()
        itemService.observeItemDetails(vaultId).collect { items -> details = items }
    }
    LaunchedEffect(vaultService, vaultEntities, details, vaultId) {
        vaultSummaries = vaultEntities.map { entity ->
            // 当前库直接取已订阅的条目数，其余库单表计数
            val count = if (entity.id == vaultId) details.size else vaultService.itemCount(entity.id)
            VaultSummaryUi(id = entity.id, name = entity.name, itemCount = count)
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            nowSeconds = currentTimeMillis() / 1000
            delay(1000)
        }
    }
    val vaultName = vaultEntities.firstOrNull { vault -> vault.id == vaultId }?.name.orEmpty()
    val texts = rememberVaultHomeTexts()
    return remember(vaultId, vaultName, details, definitions, texts, nowSeconds, vaultSummaries) {
        VaultHomeUiMapper.map(
            vaultId = vaultId,
            vaultName = vaultName,
            details = details,
            definitions = definitions,
            texts = texts,
            nowSeconds = nowSeconds,
            vaults = vaultSummaries,
        )
    }
}

@Composable
private fun rememberVaultHomeTexts(): VaultHomeTexts = VaultHomeTexts(
    categoryAll = stringResource(Res.string.vault_host_category_all),
    oneTimePassword = stringResource(Res.string.vault_host_one_time_password),
    networkUnionPay = stringResource(Res.string.vault_host_network_unionpay),
    networkOther = stringResource(Res.string.vault_host_network_other),
)

internal object VaultHomeUiMapper {
    fun map(
        vaultId: String,
        vaultName: String,
        details: List<ItemDetail>,
        definitions: List<SchemaTypeDefinition>,
        texts: VaultHomeTexts,
        nowSeconds: Long,
        vaults: List<VaultSummaryUi> = emptyList(),
    ): VaultHomeUiState =
        VaultHomeUiState(
            vaultId = vaultId,
            vaultName = vaultName,
            totalCount = details.size,
            categories = buildList {
                add(VaultCategoryUi(label = texts.categoryAll, count = details.size, typeId = null))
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
            items = buildList {
                val detailsById = details.associateBy { detail -> detail.item.id }
                details.forEach { detail ->
                    val otp = totp(detail, detailsById, nowSeconds)
                    add(
                        VaultItemUi(
                            id = detail.item.id,
                            title = detail.item.title,
                            subtitle = formatSubtitle(detail, texts),
                            typeId = detail.item.typeId,
                            icon = definitions.firstOrNull { definition -> definition.typeId == detail.item.typeId }?.icon,
                            favorite = detail.item.favorite,
                            otpCode = otp?.let { generate -> formatOtpCode(generate.code) },
                            otpSeconds = otp?.let { generate -> "${generate.remainingSeconds}s" },
                        ),
                    )
                }
            },
            vaults = vaults,
        )

    // 验证器条目直接计算验证码；登录条目按 totp 引用字段取被引用的验证器
    private fun totp(
        detail: ItemDetail,
        detailsById: Map<String, ItemDetail>,
        nowSeconds: Long,
    ): TotpCode? {
        val spec = when (detail.item.typeId) {
            BuiltinTypeIds.TOTP -> totpSpec(detail)
            BuiltinTypeIds.LOGIN -> referencedTotpSpec(detail, detailsById)
            else -> null
        } ?: return null
        return TotpGenerator.generate(spec, nowSeconds)
    }

    private fun totpSpec(detail: ItemDetail): TotpSpec? {
        val fields = detail.fields.associate { field -> field.fieldKey to field.value }
        return TotpSpec.fromValues(fields)
    }

    private fun referencedTotpSpec(detail: ItemDetail, detailsById: Map<String, ItemDetail>): TotpSpec? {
        val referencedId = detail.fields
            .firstOrNull { field -> field.fieldKey == "totp" }
            ?.value
            ?.takeIf { value -> value.isNotBlank() }
            ?: return null
        val referenced = detailsById[referencedId] ?: return null
        if (referenced.item.typeId != BuiltinTypeIds.TOTP) return null
        return totpSpec(referenced)
    }

    private fun formatSubtitle(detail: ItemDetail, texts: VaultHomeTexts): String {
        val fields = detail.fields.associate { it.fieldKey to it.value }
        return when (detail.item.typeId) {
            BuiltinTypeIds.LOGIN -> listOf("username", "email", "phone")
                .firstNotNullOfOrNull { key -> fields[key]?.takeIf { it.isNotBlank() } }
                .orEmpty()

            BuiltinTypeIds.BANK_CARD -> formatBankCard(fields, texts)
            BuiltinTypeIds.TOTP -> listOf("issuer", "account")
                .mapNotNull { key -> fields[key]?.takeIf { it.isNotBlank() } }
                .joinToString(" · ")
                .ifBlank { texts.oneTimePassword }

            else -> fields.values.firstOrNull { it.isNotBlank() }.orEmpty()
        }
    }

    private fun formatBankCard(fields: Map<String, String>, texts: VaultHomeTexts): String {
        val network = fields["network"]?.takeIf { it.isNotBlank() }?.let { networkLabel(it, texts) }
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

    private fun networkLabel(value: String, texts: VaultHomeTexts): String = when (value.lowercase()) {
        "unionpay" -> texts.networkUnionPay
        "visa" -> "Visa"
        "mastercard" -> "Mastercard"
        "other" -> texts.networkOther
        else -> value
    }
}

@Composable
internal fun VaultHost(
    vaultService: VaultService,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    modifier: Modifier = Modifier,
    fixedTabIndex: Int? = null,
) {
    var selectedVaultId by remember { mutableStateOf<String?>(null) }
    val homeState = rememberVaultHomeState(
        vaultService = vaultService,
        itemService = itemService,
        typeDefinitionService = typeDefinitionService,
        selectedVaultId = selectedVaultId,
    )
    var showAddSheet by remember { mutableStateOf(false) }
    var typeDefinitions by remember(typeDefinitionService) {
        mutableStateOf(emptyList<SchemaTypeDefinition>())
    }
    val scope = rememberCoroutineScope()
    val backStack = rememberNavBackStack(
        configuration = vaultNavConfiguration,
        VaultRoute,
    )
    val selectVault: (String) -> Unit = { vaultId ->
        scope.launch {
            vaultService.selectVault(vaultId)
            selectedVaultId = vaultId
        }
    }
    // 待输入主密码后才能切换的目标库，已解锁的库直接切换
    var unlockTargetId by remember { mutableStateOf<String?>(null) }
    var unlockReturnsBack by remember { mutableStateOf(false) }
    var unlockError by remember { mutableStateOf<String?>(null) }
    var unlocking by remember { mutableStateOf(false) }
    val unlockDebouncer = remember { Debouncer() }
    val passwordWrongMessage = stringResource(Res.string.vault_password_wrong)
    val switchVault: (Boolean, String) -> Unit = { fromManage, vaultId ->
        if (vaultService.isVaultUnlocked(vaultId)) {
            selectVault(vaultId)
            if (fromManage) backStack.removeLastOrNull()
        } else {
            unlockTargetId = vaultId
            unlockReturnsBack = fromManage
            unlockError = null
        }
    }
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
                        onItemClick = { itemId -> backStack.add(DetailRoute(itemId)) },
                        onItemDelete = { itemId ->
                            scope.launch { itemService.deleteItem(itemId) }
                        },
                        onItemFavoriteChange = { itemId, favorite ->
                            scope.launch {
                                itemService.setFavorite(itemId, favorite)
                            }
                        },
                        onSelectVault = { vaultId -> switchVault(false, vaultId) },
                        onLock = { vaultService.lockVault(homeState.vaultId) },
                        onManageVaults = { backStack.add(VaultManageRoute) },
                        fixedTabIndex = fixedTabIndex,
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

            entry<VaultManageRoute> {
                VaultManageScreen(
                    vaults = homeState.vaults,
                    currentVaultId = homeState.vaultId,
                    onBack = { backStack.removeLastOrNull() },
                    onSelectVault = { vaultId -> switchVault(true, vaultId) },
                    onCreateVault = { name, password ->
                        vaultService.createVault(name, password, currentTimeMillis())
                    },
                    onRenameVault = { vaultId, name ->
                        vaultService.renameVault(vaultId, name, currentTimeMillis())
                    },
                    onChangeMasterPassword = { vaultId, oldPassword, newPassword ->
                        vaultService.changeMasterPassword(vaultId, oldPassword, newPassword, currentTimeMillis())
                    },
                    onDeleteVault = { vaultId, password ->
                        vaultService.deleteVault(vaultId, password)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            entry<DetailRoute> { route ->
                val detail = rememberItemDetail(itemService, route.itemId)
                val schema = rememberSchemaDefinition(typeDefinitionService, detail?.item?.typeId)
                if (detail == null || schema == null) {
                    LoadingBox()
                } else {
                    ItemDetailScreen(
                        detail = detail,
                        schema = schema,
                        items = homeState.items,
                        onBack = { backStack.removeLastOrNull() },
                        onEdit = { backStack.add(EditorRoute(schema.typeId, route.itemId)) },
                        onToggleFavorite = { favorite ->
                            scope.launch {
                                itemService.setFavorite(route.itemId, favorite)
                            }
                        },
                        onDelete = {
                            scope.launch {
                                itemService.deleteItem(route.itemId)
                                backStack.removeLastOrNull()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            entry<EditorRoute> { route ->
                val schema = rememberSchemaDefinition(typeDefinitionService, route.typeId)
                val detail = rememberItemDetail(itemService, route.itemId)
                if (schema == null || (route.itemId != null && detail == null)) {
                    LoadingBox()
                } else {
                    SchemaEditorScreen(
                        schema = schema,
                        vaultName = homeState.vaultName,
                        referenceItems = homeState.items,
                        itemId = route.itemId,
                        initialTitle = detail?.item?.title.orEmpty(),
                        initialFields = detail?.fields
                            ?.associate { field -> field.fieldKey to field.value }
                            .orEmpty(),
                        onCancel = { backStack.removeLastOrNull() },
                        onSave = { title, fields ->
                            scope.launch {
                                val now = currentTimeMillis()
                                if (route.itemId == null) {
                                    itemService.createItem(
                                        vaultId = homeState.vaultId,
                                        typeId = route.typeId,
                                        title = title,
                                        fields = fields,
                                        now = now,
                                    )
                                } else {
                                    itemService.updateItem(
                                        itemId = route.itemId,
                                        title = title,
                                        fields = fields,
                                        now = now,
                                    )
                                }
                                backStack.removeLastOrNull()
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        },
    )
    unlockTargetId?.let { vaultId ->
        VaultPasswordDialog(
            title = homeState.vaults.firstOrNull { vault -> vault.id == vaultId }?.name.orEmpty(),
            message = stringResource(Res.string.vault_unlock_title),
            confirmLabel = stringResource(Res.string.vault_unlock_action),
            error = unlockError,
            onDismiss = {
                unlockTargetId = null
                unlockError = null
            },
            onConfirm = { password ->
                if (!unlocking && unlockDebouncer.tryAcquire()) {
                    scope.launch {
                        unlocking = true
                        try {
                            if (vaultService.unlockVault(vaultId, password)) {
                                selectVault(vaultId)
                                if (unlockReturnsBack) backStack.removeLastOrNull()
                                unlockTargetId = null
                                unlockError = null
                            } else {
                                unlockError = passwordWrongMessage
                            }
                        } finally {
                            unlocking = false
                        }
                    }
                }
            },
        )
    }
    if (unlocking) {
        VaultProgressDialog(message = stringResource(Res.string.vault_unlocking_progress))
    }
}

@Composable
private fun LoadingBox() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun rememberSchemaDefinition(
    typeDefinitionService: TypeDefinitionService,
    typeId: String?,
): SchemaTypeDefinition? {
    var definition by remember(typeDefinitionService, typeId) {
        mutableStateOf<SchemaTypeDefinition?>(null)
    }
    LaunchedEffect(typeDefinitionService, typeId) {
        definition = typeId?.let { typeDefinitionService.getDefinition(it) }
    }
    return definition
}

@Composable
private fun rememberItemDetail(
    itemService: ItemService,
    itemId: String?,
): ItemDetail? {
    var detail by remember(itemService, itemId) {
        mutableStateOf<ItemDetail?>(null)
    }
    LaunchedEffect(itemService, itemId) {
        if (itemId == null) {
            detail = null
        } else {
            itemService.observeItemDetail(itemId).collect { detail = it }
        }
    }
    return detail
}
