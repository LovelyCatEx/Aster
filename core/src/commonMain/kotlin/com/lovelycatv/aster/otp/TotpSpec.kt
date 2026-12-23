package com.lovelycatv.aster.otp

data class TotpSpec(
    val secret: String,
    val algorithm: TotpAlgorithm = TotpAlgorithm.SHA1,
    val digits: Int = DEFAULT_DIGITS,
    val period: Int = DEFAULT_PERIOD,
) {
    companion object {
        const val DEFAULT_DIGITS = 6
        const val DEFAULT_PERIOD = 30

        fun fromValues(values: Map<String, String>): TotpSpec? {
            val secret = values["secret"]?.takeIf { it.isNotBlank() } ?: return null
            return TotpSpec(
                secret = secret,
                algorithm = TotpAlgorithm.fromStored(values["algorithm"]),
                digits = values["digits"]?.toIntOrNull()?.takeIf { it in 6..8 } ?: DEFAULT_DIGITS,
                period = values["period"]?.toIntOrNull()?.takeIf { it > 0 } ?: DEFAULT_PERIOD,
            )
        }
    }
}
