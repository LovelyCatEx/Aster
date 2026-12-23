package com.lovelycatv.aster.crypto

/** 系统密钥解锁所需的用户校验方式。 */
enum class SystemUnlockMethod {
    /** 无需交互校验，直接读取系统密钥。 */
    DEVICE_KEY,

    /** 需通过人脸校验后读取系统密钥。 */
    BIOMETRIC_FACE,

    /** 需通过指纹校验后读取系统密钥。 */
    BIOMETRIC_FINGERPRINT,

    /** 需通过生物识别校验后读取系统密钥，平台不区分人脸与指纹。 */
    BIOMETRIC,
}
