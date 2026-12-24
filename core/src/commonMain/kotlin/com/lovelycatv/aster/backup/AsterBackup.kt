package com.lovelycatv.aster.backup

import kotlinx.serialization.Serializable

/** 备份文件的根结构，与 `.asterbackup` 文件内容一一对应。 */
@Serializable
data class AsterBackup(
    // 格式标识，固定为 FORMAT，导入时校验
    val format: String = FORMAT,
    // 结构版本号，高于应用支持的版本时拒绝导入
    val version: Int = VERSION,
    // 导出时刻，毫秒时间戳
    val createdAt: Long,
    // 导出的保险库，各库自带以备份口令包装的数据密钥
    val vaults: List<BackupVault>,
    // 类型定义原文，内置定义随资源同步，一并带入便于比对版本
    val typeDefinitions: List<BackupDefinition> = emptyList(),
    // 枚举定义原文，内容约定与类型定义相同
    val enumDefinitions: List<BackupDefinition> = emptyList(),
) {
    companion object {
        const val FORMAT = "aster-backup"
        const val VERSION = 1
    }
}
