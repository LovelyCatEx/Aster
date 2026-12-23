package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.otp.TotpGenerator
import com.lovelycatv.aster.otp.TotpSpec
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.first

/**
 * iOS 自动填充扩展的 Kotlin 桥接入口。
 *
 * 扩展与主应用运行在不同进程，不能共用主应用的 Koin 容器，因此此处直接构造数据库与数据服务。
 */
object AutofillBridge {
    private val database by lazy { createAsterDatabase() }
    private val vaultService by lazy { VaultService(database.vaultDao()) }
    private val itemService by lazy { ItemService(database) }
    private val typeDefinitionService by lazy { TypeDefinitionService(database.typeDefinitionDao()) }

    suspend fun loadPasswordCandidates(): List<PasswordCandidate> {
        // 1. 读取默认保险库的条目与类型定义
        val vault = vaultService.ensureDefaultVault(currentTimeMillis())
        val details = itemService.observeItemDetails(vault.id).first()
        val definitions = typeDefinitionService.listDefinitions()

        // 2. 按 provides 映射生成候选项，仅保留同时具备用户名与密码的条目
        return AutofillCandidateMapper.fromDetails(details, definitions).mapNotNull { candidate ->
            val username = candidate.values[AutofillFieldType.USERNAME] ?: return@mapNotNull null
            val password = candidate.values[AutofillFieldType.PASSWORD] ?: return@mapNotNull null
            PasswordCandidate(title = candidate.title, username = username, password = password)
        }
    }

    suspend fun loadOneTimeCodes(): List<String> {
        // 1. 读取默认保险库的条目
        val vault = vaultService.ensureDefaultVault(currentTimeMillis())
        val details = itemService.observeItemDetails(vault.id).first()

        // 2. 逐个 TOTP 条目按字段生成当前验证码
        val nowSeconds = currentTimeMillis() / 1000
        return details
            .filter { detail -> detail.item.typeId == BuiltinTypeIds.TOTP }
            .mapNotNull { detail ->
                val values = detail.fields.associate { field -> field.fieldKey to field.value }
                val spec = TotpSpec.fromValues(values) ?: return@mapNotNull null
                TotpGenerator.generate(spec, nowSeconds)?.code
            }
    }
}
