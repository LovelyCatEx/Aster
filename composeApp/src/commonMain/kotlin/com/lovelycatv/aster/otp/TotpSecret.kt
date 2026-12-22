package com.lovelycatv.aster.otp

import com.lovelycatv.aster.common.Base32

// 验证器密钥须为可解码的 Base32；otpauth 链接由编辑器先行解析为密钥后写入
object TotpSecret {
    fun isValid(value: String): Boolean {
        if (value.isBlank()) return false
        if (value.startsWith("otpauth://", ignoreCase = true)) return false
        return Base32.decode(value)?.isNotEmpty() == true
    }
}
