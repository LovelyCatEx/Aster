package com.lovelycatv.aster.db.entity

/** 保险库数据密钥的包装方式。 */
enum class VaultKeyWrapperType {
    /** 主密码派生的密钥包装。 */
    PASSWORD,

    /** 平台密钥库持有的密钥包装。 */
    SYSTEM,
}
