package com.lovelycatv.aster.backup

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

// 桌面端使用 AWT 文件对话框，读写放到 IO 线程
actual suspend fun saveBackupFile(suggestedName: String, content: String): String? =
    withContext(Dispatchers.IO) {
        val dialog = FileDialog(null as Frame?, "Export backup", FileDialog.SAVE).apply {
            file = suggestedName
        }
        dialog.isVisible = true
        val directory = dialog.directory ?: return@withContext null
        val fileName = dialog.file ?: return@withContext null
        val target = File(directory, fileName)
        if (runCatching { target.writeText(content) }.isFailure) return@withContext null
        target.name
    }
