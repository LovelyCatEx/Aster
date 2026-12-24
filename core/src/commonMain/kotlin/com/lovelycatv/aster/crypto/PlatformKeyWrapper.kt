package com.lovelycatv.aster.crypto

/** 平台密钥库对数据密钥的包装，[mac] 为空表示算法自带完整性校验。 */
data class PlatformKeyWrapper(
    // 初始向量，base64 文本
    val iv: String,
    // 数据密钥密文，base64 文本
    val ciphertext: String,
    // 密文校验值，base64 文本
    val mac: String? = null,
)
