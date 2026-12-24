package com.lovelycatv.aster.generator

/** 密码生成的候选字符集，字符表内的每个字符等概率参与抽取。 */
enum class PasswordCharset(val characters: String) {
    /** 大写英文字母 A–Z。 */
    UPPER("ABCDEFGHIJKLMNOPQRSTUVWXYZ"),

    /** 小写英文字母 a–z。 */
    LOWER("abcdefghijklmnopqrstuvwxyz"),

    /** 十进制数字 0–9。 */
    DIGIT("0123456789"),

    /** 常见 ASCII 符号。 */
    SYMBOL("!@#$%^&*()-_=+[]{}:,.?/"),
}
