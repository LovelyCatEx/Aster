package com.lovelycatv.aster.backup

/** 让用户选择位置保存备份文本，返回最终文件名，用户取消或失败时返回 null。 */
expect suspend fun saveBackupFile(suggestedName: String, content: String): String?
