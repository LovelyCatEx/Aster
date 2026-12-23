package com.lovelycatv.aster.crypto

import java.security.SecureRandom

actual fun randomBytes(size: Int): ByteArray {
    val bytes = ByteArray(size)
    SecureRandom().nextBytes(bytes)
    return bytes
}
