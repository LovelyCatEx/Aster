package com.lovelycatv.aster.crypto

/** 解密 [aesCbcEncrypt] 生成的密文，密钥、初始向量或填充不合法时返回 null。 */
expect fun aesCbcDecrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray?
