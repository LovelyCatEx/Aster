package com.lovelycatv.aster.backup

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

// 经系统文档框架选择保存位置并写入文本，内容写入放到 IO 线程
actual suspend fun saveBackupFile(suggestedName: String, content: String): String? {
    val resolver = AndroidBackupContext.activity?.contentResolver ?: return null

    fun displayName(target: Uri): String? = runCatching {
        resolver.query(target, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    val uri = suspendCancellableCoroutine<Uri?> { continuation ->
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("application/octet-stream")
            .putExtra(Intent.EXTRA_TITLE, suggestedName)
        val launched = AndroidBackupContext.launch(
            AndroidBackupContext.REQUEST_SAVE_BACKUP,
            intent,
        ) { resultCode, data ->
            val target = if (resultCode == Activity.RESULT_OK) data?.data else null
            if (continuation.isActive) continuation.resume(target)
        }
        if (!launched && continuation.isActive) continuation.resume(null)
    } ?: return null

    val written = withContext(Dispatchers.IO) {
        runCatching {
            val stream = resolver.openOutputStream(uri) ?: return@runCatching false
            stream.use { output -> output.write(content.encodeToByteArray()) }
            true
        }.getOrDefault(false)
    }
    if (!written) return null
    return withContext(Dispatchers.IO) { displayName(uri) } ?: suggestedName
}
