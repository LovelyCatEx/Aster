package com.lovelycatv.aster.otp

data class TotpCode(
    val code: String,
    val remainingSeconds: Int,
)
