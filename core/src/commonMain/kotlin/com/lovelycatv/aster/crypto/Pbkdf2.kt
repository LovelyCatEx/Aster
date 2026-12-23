package com.lovelycatv.aster.crypto

/**
 * 以 PBKDF2-HMAC-SHA256 从 [password] 与 [salt] 派生 [outputSize] 字节密钥。
 *
 * [password] 为 UTF-8 编码的字节序列，[iterations] 为迭代次数。
 */
expect fun pbkdf2HmacSha256(password: ByteArray, salt: ByteArray, iterations: Int, outputSize: Int): ByteArray
