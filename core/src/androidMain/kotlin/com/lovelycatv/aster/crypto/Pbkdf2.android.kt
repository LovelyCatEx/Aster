package com.lovelycatv.aster.crypto

import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

actual fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int, outputSize: Int): ByteArray {
    // JCE 将 char 序列按 UTF-8 编码为口令字节，先按 UTF-8 解码为字符可还原原始字节
    val chars = password.decodeToString().toCharArray()
    val spec = PBEKeySpec(chars, salt, iterations, outputSize * 8)
    return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
}
