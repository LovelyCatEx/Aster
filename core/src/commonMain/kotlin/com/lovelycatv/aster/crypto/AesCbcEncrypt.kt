package com.lovelycatv.aster.crypto

/** 以 AES-256-CBC 与 PKCS7 填充加密 [data]，[key] 为 32 字节，[iv] 为 16 字节。 */
expect fun aesCbcEncrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray
