package com.lovelycatv.aster.db.service

import com.lovelycatv.aster.db.entity.VaultEntity

/** 保险库新建、重命名与删除的校验与执行结果。 */
sealed interface VaultCreationResult {
    /** 新建成功。 */
    data class Created(
        // 新建后的保险库
        val vault: VaultEntity,
    ) : VaultCreationResult

    /** 重命名成功。 */
    data class Renamed(
        // 重命名后的保险库
        val vault: VaultEntity,
    ) : VaultCreationResult

    /** 删除成功。 */
    data class Deleted(
        // 删除后回落的当前库标识，没有剩余库时为 null
        val fallbackVaultId: String?,
    ) : VaultCreationResult

    /** 名称为空。 */
    data object BlankName : VaultCreationResult

    /** 名称与其它保险库重复。 */
    data object DuplicateName : VaultCreationResult

    /** 目标保险库不存在。 */
    data object NotFound : VaultCreationResult

    /** 主密码为空。 */
    data object EmptyPassword : VaultCreationResult

    /** 主密码与保险库密钥包装不匹配。 */
    data object WrongPassword : VaultCreationResult

    /** 主密码修改成功。 */
    data object PasswordChanged : VaultCreationResult
}
