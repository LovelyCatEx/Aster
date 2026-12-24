package com.lovelycatv.aster.generator

/** 生成结果与其信息熵。 */
data class GeneratedSecret(
    // 生成的密码或口令原文
    val value: String,
    // 取值空间的熵估计，单位 bit
    val entropyBits: Double,
)
