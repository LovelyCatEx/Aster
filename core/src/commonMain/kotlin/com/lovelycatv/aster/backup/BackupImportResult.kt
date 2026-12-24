package com.lovelycatv.aster.backup

/** 备份导入的结果。 */
sealed interface BackupImportResult {
    /** 导入成功。 */
    data class Success(
        // 新建的保险库名称，重名时已追加序号
        val vaultNames: List<String>,
        // 导入的条目总数
        val itemCount: Int,
    ) : BackupImportResult

    /** 文件内容不是合法的备份格式。 */
    data object InvalidFile : BackupImportResult

    /** 备份版本高于当前应用支持的版本。 */
    data object UnsupportedVersion : BackupImportResult

    /** 备份中没有任何保险库。 */
    data object EmptyBackup : BackupImportResult
}
