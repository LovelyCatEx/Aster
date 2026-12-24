package com.lovelycatv.aster.backup

import android.app.Activity
import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

// 经系统文档框架选取文件并读取文本，读取放到 IO 线程
actual suspend fun pickBackupFile(): String? {
    val resolver = AndroidBackupContext.activity?.contentResolver ?: return null
    val uri = suspendCancellableCoroutine<Uri?> { continuation ->
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("*/*")
        val launched = AndroidBackupContext.launch(
            AndroidBackupContext.REQUEST_PICK_BACKUP,
            intent,
        ) { resultCode, data ->
            val target = if (resultCode == Activity.RESULT_OK) data?.data else null
            if (continuation.isActive) continuation.resume(target)
        }
        if (!launched && continuation.isActive) continuation.resume(null)
    } ?: return null
    return withContext(Dispatchers.IO) {
        runCatching {
            resolver.openInputStream(uri)?.use { stream -> stream.readBytes().decodeToString() }
        }.getOrNull()
    }
}
