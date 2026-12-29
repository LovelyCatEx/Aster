package com.lovelycatv.aster.ui.page.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.lovelycatv.aster.db.entity.VaultEntity
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.dsl.InternalTypeIds
import com.lovelycatv.aster.dsl.SchemaTypeDefinition
import com.lovelycatv.aster.otp.TotpCode
import com.lovelycatv.aster.otp.TotpGenerator
import com.lovelycatv.aster.otp.TotpSpec
import com.lovelycatv.aster.resources.Res
import com.lovelycatv.aster.resources.vault_host_category_all
import com.lovelycatv.aster.resources.vault_home_favorites
import com.lovelycatv.aster.resources.vault_host_folder
import com.lovelycatv.aster.resources.vault_host_network_other
import com.lovelycatv.aster.resources.vault_host_network_unionpay
import com.lovelycatv.aster.resources.vault_host_one_time_password
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import org.jetbrains.compose.resources.stringResource

// 库页的分类筛选：全部条目、收藏条目或某个条目类型
internal sealed interface VaultCategoryFilter {
    // 不做分类筛选
    data object All : VaultCategoryFilter

    // 只保留收藏条目
    data object Favorites : VaultCategoryFilter

    // 只保留指定类型的条目
    data class Type(val typeId: String) : VaultCategoryFilter
}

internal data class VaultCategoryUi(
    val label: String,
    val count: Int,
    val filter: VaultCategoryFilter,
)

// 文件夹条目在类型定义之外，使用固定的文件夹图标名
private const val FOLDER_ICON = "folder"

// 由界面层解析后的文案，mapper 不依赖 Compose 资源
internal data class VaultHomeTexts(
    val categoryAll: String,
    val favorites: String,
    val oneTimePassword: String,
    val networkUnionPay: String,
    val networkOther: String,
    val folder: String,
)

internal data class VaultItemUi(
    val id: Long,
    val title: String,
    val subtitle: String,
    val typeId: String,
    // 所属文件夹标识，0 表示位于顶层
    val folderId: Long = 0,
    val icon: String? = null,
    val favorite: Boolean = false,
    val otpCode: String? = null,
    val otpSeconds: String? = null,
)

internal data class VaultSummaryUi(
    // 保险库标识
    val id: Long,
    // 保险库名称
    val name: String,
    // 保险库内的条目数
    val itemCount: Int,
)

internal data class VaultHomeUiState(
    // 当前库标识，没有当前库时为 0
    val vaultId: Long,
    val vaultName: String,
    val totalCount: Int,
    val categories: List<VaultCategoryUi>,
    val items: List<VaultItemUi>,
    val vaults: List<VaultSummaryUi> = emptyList(),
    // 标题校验失败而被丢弃的条目数
    val undecryptableCount: Int = 0,
)

// 按位数中分便于读数，复制仍取原始数字
internal fun formatOtpCode(code: String): String =
    code.chunked((code.length + 1) / 2).joinToString(" ")

@Composable
internal fun rememberVaultHomeState(
    vaultService: VaultService,
    itemService: ItemService,
    typeDefinitionService: TypeDefinitionService,
    selectedVaultId: Long? = null,
): VaultHomeUiState {
    // 自增主键从 1 开始，0 表示没有当前库
    var vaultId by remember { mutableStateOf(0L) }
    var vaultEntities by remember { mutableStateOf(emptyList<VaultEntity>()) }
    var vaultSummaries by remember { mutableStateOf(emptyList<VaultSummaryUi>()) }
    var definitions by remember { mutableStateOf(emptyList<SchemaTypeDefinition>()) }
    var details by remember { mutableStateOf(emptyList<ItemDetail>()) }
    var undecryptableCount by remember { mutableStateOf(0) }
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
        vaultId = vaultService.currentVault()?.id ?: 0L
    }
    LaunchedEffect(itemService, vaultId) {
        if (vaultId == 0L) return@LaunchedEffect
        details = emptyList()
        undecryptableCount = 0
        itemService.observeItemDetails(vaultId).collect { result ->
            details = result.details
            undecryptableCount = result.undecryptableCount
        }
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
    return remember(
        vaultId,
        vaultName,
        details,
        definitions,
        texts,
        nowSeconds,
        vaultSummaries,
        undecryptableCount,
    ) {
        VaultHomeUiMapper.map(
            vaultId = vaultId,
            vaultName = vaultName,
            details = details,
            definitions = definitions,
            texts = texts,
            nowSeconds = nowSeconds,
            vaults = vaultSummaries,
            undecryptableCount = undecryptableCount,
        )
    }
}

@Composable
private fun rememberVaultHomeTexts(): VaultHomeTexts = VaultHomeTexts(
    categoryAll = stringResource(Res.string.vault_host_category_all),
    favorites = stringResource(Res.string.vault_home_favorites),
    oneTimePassword = stringResource(Res.string.vault_host_one_time_password),
    networkUnionPay = stringResource(Res.string.vault_host_network_unionpay),
    networkOther = stringResource(Res.string.vault_host_network_other),
    folder = stringResource(Res.string.vault_host_folder),
)

internal object VaultHomeUiMapper {
    fun map(
        vaultId: Long,
        vaultName: String,
        details: List<ItemDetail>,
        definitions: List<SchemaTypeDefinition>,
        texts: VaultHomeTexts,
        nowSeconds: Long,
        vaults: List<VaultSummaryUi> = emptyList(),
        undecryptableCount: Int = 0,
    ): VaultHomeUiState =
        VaultHomeUiState(
            vaultId = vaultId,
            vaultName = vaultName,
            totalCount = details.size,
            categories = buildList {
                add(VaultCategoryUi(label = texts.categoryAll, count = details.size, filter = VaultCategoryFilter.All))
                add(
                    VaultCategoryUi(
                        label = texts.favorites,
                        count = details.count { detail -> detail.item.favorite },
                        filter = VaultCategoryFilter.Favorites,
                    ),
                )
                definitions.forEach { definition ->
                    add(
                        VaultCategoryUi(
                            label = definition.displayName,
                            count = details.count { it.item.typeId == definition.typeId },
                            filter = VaultCategoryFilter.Type(definition.typeId),
                        ),
                    )
                }
            },
            items = buildList {
                val detailsById = details.associateBy { detail -> detail.item.id }
                // 文件夹排在条目前面，组内保持原有顺序
                val orderedDetails = details.sortedBy { detail ->
                    if (detail.item.typeId == InternalTypeIds.DIRECTORY) 0 else 1
                }
                orderedDetails.forEach { detail ->
                    val folder = detail.item.typeId == InternalTypeIds.DIRECTORY
                    val otp = totp(detail, detailsById, nowSeconds)
                    add(
                        VaultItemUi(
                            id = detail.item.id,
                            title = detail.item.title,
                            subtitle = if (folder) texts.folder else formatSubtitle(detail, texts),
                            typeId = detail.item.typeId,
                            folderId = detail.item.folderId,
                            icon = if (folder) {
                                FOLDER_ICON
                            } else {
                                definitions.firstOrNull { definition -> definition.typeId == detail.item.typeId }?.icon
                            },
                            favorite = detail.item.favorite,
                            otpCode = otp?.let { generate -> formatOtpCode(generate.code) },
                            otpSeconds = otp?.let { generate -> "${generate.remainingSeconds}s" },
                        ),
                    )
                }
            },
            vaults = vaults,
            undecryptableCount = undecryptableCount,
        )

    // 验证器条目直接计算验证码；登录条目按 totp 引用字段取被引用的验证器
    private fun totp(
        detail: ItemDetail,
        detailsById: Map<Long, ItemDetail>,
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

    private fun referencedTotpSpec(detail: ItemDetail, detailsById: Map<Long, ItemDetail>): TotpSpec? {
        val referencedId = detail.fields
            .firstOrNull { field -> field.fieldKey == "totp" }
            ?.value
            ?.toLongOrNull()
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

// 仅供 @Preview 使用，运行期状态由 Room 数据生成
internal val previewVaultHomeState = VaultHomeUiState(
    vaultId = 1L,
    vaultName = "My vault",
    totalCount = 24,
    categories = listOf(
        VaultCategoryUi("All", 24, filter = VaultCategoryFilter.All),
        VaultCategoryUi("Favorites", 3, filter = VaultCategoryFilter.Favorites),
        VaultCategoryUi("登录凭证", 12, filter = VaultCategoryFilter.Type(BuiltinTypeIds.LOGIN)),
        VaultCategoryUi("验证器", 6, filter = VaultCategoryFilter.Type(BuiltinTypeIds.TOTP)),
        VaultCategoryUi("银行卡", 4, filter = VaultCategoryFilter.Type(BuiltinTypeIds.BANK_CARD)),
        VaultCategoryUi("安全笔记", 2, filter = VaultCategoryFilter.Type(BuiltinTypeIds.NOTE)),
        VaultCategoryUi("身份信息", 0, filter = VaultCategoryFilter.Type(BuiltinTypeIds.IDENTITY)),
    ),
    items = listOf(
        VaultItemUi(
            id = 1L,
            title = "Personal email",
            subtitle = "alex@example.com",
            typeId = BuiltinTypeIds.LOGIN,
            icon = "key",
        ),
        VaultItemUi(
            id = 2L,
            title = "Work account",
            subtitle = "One-time password",
            typeId = BuiltinTypeIds.TOTP,
            icon = "clock",
            otpCode = "482 196",
            otpSeconds = "18s",
        ),
        VaultItemUi(
            id = 3L,
            title = "Everyday card",
            subtitle = "Visa  ••••  4829",
            typeId = BuiltinTypeIds.BANK_CARD,
            icon = "card",
            favorite = true,
        ),
        VaultItemUi(
            id = 4L,
            title = "Recovery codes",
            subtitle = "Secure note · 8 backup codes",
            typeId = BuiltinTypeIds.NOTE,
            icon = "note",
        ),
    ),
    vaults = listOf(
        VaultSummaryUi(id = 1L, name = "My vault", itemCount = 24),
        VaultSummaryUi(id = 2L, name = "Work", itemCount = 8),
    ),
)
