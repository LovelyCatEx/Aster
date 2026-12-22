package com.lovelycatv.aster.otp

enum class TotpAlgorithm {
    SHA1,
    SHA256,
    SHA512;

    companion object {
        // 未识别的存量值按 RFC 6238 默认算法处理
        fun fromStored(value: String?): TotpAlgorithm = when (value?.lowercase()) {
            "sha256" -> SHA256
            "sha512" -> SHA512
            else -> SHA1
        }
    }
}
