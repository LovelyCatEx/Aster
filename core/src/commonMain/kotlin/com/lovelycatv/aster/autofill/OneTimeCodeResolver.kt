package com.lovelycatv.aster.autofill

import com.lovelycatv.aster.db.service.ItemDetail
import com.lovelycatv.aster.dsl.BuiltinTypeIds
import com.lovelycatv.aster.otp.TotpGenerator
import com.lovelycatv.aster.otp.TotpSpec

/**
 * 验证器候选的站点匹配与验证码生成。
 *
 * 站点来自引用该验证器的登录条目的 host 字段；未关联登录条目时按验证器发行方名称匹配域名标签。
 */
object OneTimeCodeResolver {
    fun candidates(details: List<ItemDetail>, serviceIdentifier: String?): List<OneTimeCodeCandidate> {
        // 1. 收集全部 TOTP 条目
        val totpDetails = details.filter { detail -> detail.item.typeId == BuiltinTypeIds.TOTP }
        if (totpDetails.isEmpty()) return emptyList()

        // 2. 建立验证器条目到站点域名的关联：登录条目的 totp 字段保存验证器条目 id
        val domainsByTotp = mutableMapOf<Long, MutableList<String>>()
        details.filter { detail -> detail.item.typeId == BuiltinTypeIds.LOGIN }.forEach { login ->
            val fields = login.fields.associate { field -> field.fieldKey to field.value }
            val totpId = fields["totp"]?.toLongOrNull() ?: return@forEach
            val domain = normalizeIdentifier(fields["host"]) ?: return@forEach
            domainsByTotp.getOrPut(totpId) { mutableListOf() }.add(domain)
        }

        // 3. 组装候选，携带发行方名称用于后续匹配
        val entries = totpDetails.map { detail ->
            val fields = detail.fields.associate { field -> field.fieldKey to field.value }
            val label = listOfNotNull(
                fields["issuer"]?.takeIf { value -> value.isNotBlank() },
                fields["account"]?.takeIf { value -> value.isNotBlank() },
            ).joinToString(" · ").ifBlank { detail.item.title }
            OneTimeCodeCandidate(
                recordId = detail.item.id.toString(),
                label = label,
                serviceIdentifiers = domainsByTotp[detail.item.id].orEmpty().distinct(),
            ) to fields["issuer"]
        }

        // 4. 未指定站点时返回全部候选
        val target = normalizeIdentifier(serviceIdentifier) ?: return entries.map { entry -> entry.first }

        // 5. 指定站点时只保留命中关联域名或发行方名称的候选
        return entries
            .filter { (candidate, issuer) ->
                candidate.serviceIdentifiers.any { domain -> matches(target, domain) } ||
                    issuerMatches(issuer, target)
            }
            .map { entry -> entry.first }
    }

    fun generateCode(details: List<ItemDetail>, recordId: String, nowSeconds: Long): String? {
        // 1. 定位验证器条目并读取字段
        val itemId = recordId.toLongOrNull() ?: return null
        val detail = details.firstOrNull { item -> item.item.id == itemId } ?: return null
        val values = detail.fields.associate { field -> field.fieldKey to field.value }

        // 2. 按字段生成当前验证码
        val spec = TotpSpec.fromValues(values) ?: return null
        return TotpGenerator.generate(spec, nowSeconds)?.code
    }

    // 去掉协议、路径、端口与 www 前缀，返回小写主机名
    private fun normalizeIdentifier(value: String?): String? {
        val raw = value?.trim()?.lowercase()?.takeIf { text -> text.isNotEmpty() } ?: return null
        val withoutScheme = raw.substringAfter("://", raw)
        val host = withoutScheme
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .substringBefore(':')
            .removePrefix("www.")
        return host.takeIf { text -> text.isNotEmpty() }
    }

    private fun matches(target: String, domain: String): Boolean =
        target == domain || target.endsWith(".$domain") || domain.endsWith(".$target")

    private fun issuerMatches(issuer: String?, target: String): Boolean {
        val normalized = issuer?.lowercase()?.filter { char -> char.isLetterOrDigit() } ?: return false
        if (normalized.isEmpty()) return false
        return target.split('.').any { label -> label == normalized }
    }
}
