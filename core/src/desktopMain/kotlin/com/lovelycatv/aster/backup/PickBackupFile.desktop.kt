package com.lovelycatv.aster.backup

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

// 桌面端使用 AWT 文件对话框，读取放到 IO 线程
actual suspend fun pickBackupFile(): String? = withContext(Dispatchers.IO) {
    val dialog = FileDialog(null as Frame?, "Import backup", FileDialog.LOAD)
    dialog.isVisible = true
    val directory = dialog.directory ?: return@withContext null
    val fileName = dialog.file ?: return@withContext null
    runCatching { File(directory, fileName).readText() }.getOrNull()
}
