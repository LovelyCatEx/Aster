package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.createAsterDatabase
import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.db.service.ItemService
import com.lovelycatv.aster.db.service.TypeDefinitionService
import com.lovelycatv.aster.db.service.VaultService
import com.lovelycatv.aster.db.service.VaultSession
import com.lovelycatv.aster.util.currentTimeMillis
import kotlinx.coroutines.flow.first

/**
 * iOS 自动填充扩展的 Kotlin 桥接入口。
 *
 * 扩展与主应用运行在不同进程，不能共用主应用的 Koin 容器，因此此处直接构造数据库与数据服务。
 */
object AutofillBridge {
    private val database by lazy { createAsterDatabase() }
    private val session by lazy { VaultSession() }
    private val vaultService by lazy { VaultService(database, session) }
    private val itemService by lazy { ItemService(database, session) }
    private val typeDefinitionService by lazy {
        TypeDefinitionService(database.typeDefinitionDao(), database.enumDefinitionDao())
    }

    suspend fun loadPasswordCandidates(): List<PasswordCandidate> {
        // 1. 读取当前保险库的条目与类型定义
        val details = loadDetails()
        val definitions = typeDefinitionService.listDefinitions()

        // 2. 按 provides 映射生成候选项，仅保留同时具备用户名与密码的条目
        return AutofillCandidateMapper.fromDetails(details, definitions).mapNotNull { candidate ->
            val username = candidate.values[AutofillFieldType.USERNAME] ?: return@mapNotNull null
            val password = candidate.values[AutofillFieldType.PASSWORD] ?: return@mapNotNull null
            PasswordCandidate(title = candidate.title, username = username, password = password)
        }
    }

    suspend fun loadOneTimeCodeCandidates(serviceIdentifier: String?): List<OneTimeCodeCandidate> {
        // 1. 读取当前保险库的全部条目
        val details = loadDetails()

        // 2. 优先返回按站点匹配的验证器候选，无匹配时返回全部候选供手动选择
        val matched = OneTimeCodeResolver.candidates(details, serviceIdentifier)
        if (serviceIdentifier.isNullOrBlank() || matched.isNotEmpty()) return matched
        return OneTimeCodeResolver.candidates(details, null)
    }

    suspend fun loadOneTimeCode(recordId: String?, serviceIdentifier: String?): String? {
        // 1. 读取当前保险库的全部条目
        val details = loadDetails()
        val nowSeconds = currentTimeMillis() / 1000

        // 2. 按身份记录中的条目 id 直接定位验证器
        if (!recordId.isNullOrBlank()) {
            return OneTimeCodeResolver.generateCode(details, recordId, nowSeconds)
        }

        // 3. 无条目 id 时按站点匹配，命中首个候选
        val candidate = OneTimeCodeResolver.candidates(details, serviceIdentifier).firstOrNull() ?: return null
        return OneTimeCodeResolver.generateCode(details, candidate.recordId, nowSeconds)
    }

    private suspend fun loadDetails(): List<ItemDetail> {
        // 1. 读取当前保险库，没有库时无条目
        val vault = vaultService.currentVault() ?: return emptyList()

        // 2. 库未解锁时尝试系统密钥解锁，仍锁定时读取结果为空列表
        if (!vaultService.isVaultUnlocked(vault.id)) {
            vaultService.unlockVaultWithSystemKey(vault.id)
        }
        return itemService.observeItemDetails(vault.id).first().details
    }
}
