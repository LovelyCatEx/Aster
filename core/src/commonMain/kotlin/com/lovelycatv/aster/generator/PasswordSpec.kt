package com.lovelycatv.aster.generator

/** 密码生成参数。 */
data class PasswordSpec(
    // 启用的字符集，空集合时无法生成
    val charsets: Set<PasswordCharset>,
    // 生成字符数量，取值 6–64
    val length: Int,
    // 是否排除易混淆字符 0、O、1、l、I
    val excludeAmbiguous: Boolean = false,
)
