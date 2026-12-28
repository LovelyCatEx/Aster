package com.lovelycatv.aster.db.service

/** 当前保险库的生物识别状态及最近一次变更结果。 */
enum class BiometricStatus {
    UNAVAILABLE,
    DISABLED,
    ENABLED,
    AUTHENTICATION_FAILED,
    SAVE_FAILED,
    DELETE_FAILED,
}
