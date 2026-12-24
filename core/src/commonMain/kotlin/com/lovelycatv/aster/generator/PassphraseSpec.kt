package com.lovelycatv.aster.generator

/** 口令生成参数。 */
data class PassphraseSpec(
    // 单词数量，取值 4–10
    val wordCount: Int,
    // 每个单词首字母是否大写
    val capitalize: Boolean = false,
    // 末尾是否追加两位数字
    val appendDigits: Boolean = false,
    // 末尾是否追加一位符号
    val appendSymbol: Boolean = false,
)
