package com.lovelycatv.aster.autofill

/**
 * 自动填充扩展使用的账号密码候选项，供 Swift 侧直接读取标题与凭据。
 */
data class PasswordCandidate(
    // 条目名称，显示在系统自动填充列表中
    val title: String,
    // 填充到用户名输入框的值
    val username: String,
    // 填充到密码输入框的值
    val password: String,
)
