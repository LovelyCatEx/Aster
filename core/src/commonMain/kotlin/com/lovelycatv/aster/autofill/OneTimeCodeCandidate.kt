package com.lovelycatv.aster.autofill

/**
 * 验证器候选：一个 TOTP 条目及其可匹配的站点域名，供自动填充扩展按站点筛选与展示。
 */
data class OneTimeCodeCandidate(
    // TOTP 条目的 id，扩展回传用户选择结果时使用
    val recordId: String,
    // 展示名称，由发行方与账号拼接，例如 "GitHub · alex"
    val label: String,
    // 可匹配的站点域名列表，来自引用该验证器的登录条目 host 字段，例如 ["github.com"]
    val serviceIdentifiers: List<String>,
)
