package com.lovelycatv.aster.otp

data class OtpAuthUri(
    val issuer: String?,
    val account: String?,
    val secret: String,
    val algorithm: String?,
    val digits: Int?,
    val period: Int?,
)
