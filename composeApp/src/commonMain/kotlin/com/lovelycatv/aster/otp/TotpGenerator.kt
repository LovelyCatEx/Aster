package com.lovelycatv.aster.otp

import com.lovelycatv.aster.common.Base32
import org.kotlincrypto.core.mac.Mac
import org.kotlincrypto.macs.hmac.sha1.HmacSHA1
import org.kotlincrypto.macs.hmac.sha2.HmacSHA256
import org.kotlincrypto.macs.hmac.sha2.HmacSHA512

// RFC 6238 TOTP：HMAC(secret, 时间计数器) 后按动态截断取十进制验证码
object TotpGenerator {
    fun generate(spec: TotpSpec, epochSeconds: Long): TotpCode? {
        val secret = Base32.decode(spec.secret) ?: return null
        if (secret.isEmpty()) return null
        val digits = spec.digits.coerceIn(6, 8)
        val period = spec.period.coerceAtLeast(1)
        val counter = epochSeconds / period
        val message = ByteArray(8) { index ->
            (counter ushr (56 - index * 8)).toByte()
        }
        val mac: Mac = when (spec.algorithm) {
            TotpAlgorithm.SHA1 -> HmacSHA1(secret)
            TotpAlgorithm.SHA256 -> HmacSHA256(secret)
            TotpAlgorithm.SHA512 -> HmacSHA512(secret)
        }
        mac.update(message)
        val digest = mac.doFinal()
        val offset = digest[digest.size - 1].toInt() and 0x0F
        val binary = ((digest[offset].toInt() and 0x7F) shl 24) or
            ((digest[offset + 1].toInt() and 0xFF) shl 16) or
            ((digest[offset + 2].toInt() and 0xFF) shl 8) or
            (digest[offset + 3].toInt() and 0xFF)
        var modulo = 1
        repeat(digits) { modulo *= 10 }
        val code = (binary % modulo).toString().padStart(digits, '0')
        val remaining = (period - (epochSeconds % period)).toInt()
        return TotpCode(code = code, remainingSeconds = remaining)
    }
}
