package com.lovelycatv.aster.backup

/** 让用户选取备份文件并返回其文本内容，用户取消或读取失败时返回 null。 */
expect suspend fun pickBackupFile(): String?
