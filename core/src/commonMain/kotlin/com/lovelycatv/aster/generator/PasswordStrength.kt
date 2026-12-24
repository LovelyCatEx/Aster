package com.lovelycatv.aster.generator

/** 强度等级，由熵阈值划分，界面按等级展示条数与文案。 */
enum class PasswordStrength {
    /** 熵低于 40 bit。 */
    WEAK,

    /** 熵在 40 至 60 bit 之间。 */
    FAIR,

    /** 熵在 60 至 85 bit 之间。 */
    MEDIUM,

    /** 熵不低于 85 bit。 */
    STRONG;

    companion object {
        /** 按 [entropyBits] 判定等级。 */
        fun of(entropyBits: Double): PasswordStrength = when {
            entropyBits < 40.0 -> WEAK
            entropyBits < 60.0 -> FAIR
            entropyBits < 85.0 -> MEDIUM
            else -> STRONG
        }
    }
}
