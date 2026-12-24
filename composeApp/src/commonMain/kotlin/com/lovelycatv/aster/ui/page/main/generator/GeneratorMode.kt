package com.lovelycatv.aster.ui.page.main.generator

/** 生成器模式，决定界面展示的参数组与生成算法。 */
internal enum class GeneratorMode {
    /** 按字符集与长度生成随机密码。 */
    PASSWORD,

    /** 按单词数量与后缀生成连字符口令。 */
    PASSPHRASE,
}
