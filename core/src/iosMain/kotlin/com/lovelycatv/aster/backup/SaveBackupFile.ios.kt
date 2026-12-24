package com.lovelycatv.aster.backup

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.convert
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.*
import platform.UIKit.*
import kotlin.coroutines.resume

// iOS 无文档保存授权接口，先把内容写入临时文件再经分享面板交给用户选择去向
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual suspend fun saveBackupFile(suggestedName: String, content: String): String? =
    suspendCancellableCoroutine { continuation ->
        val presenter = IosBackupDocumentDelegate.presenter()
        if (presenter == null) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        // 1. 将文本写入临时目录
        val path = NSTemporaryDirectory() + suggestedName
        val bytes = content.encodeToByteArray()
        val data = if (bytes.isEmpty()) {
            NSData.create(bytes = null, length = 0uL)
        } else {
            bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.convert())
            }
        }
        if (!data.writeToFile(path, atomically = true)) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }

        // 2. 经分享面板把文件交给用户，完成后按用户是否取消回调
        val url = NSURL.fileURLWithPath(path)
        val controller = UIActivityViewController(
            activityItems = listOf(url),
            applicationActivities = null,
        )
        controller.completionWithItemsHandler = { _, completed, _, _ ->
            if (continuation.isActive) continuation.resume(if (completed) suggestedName else null)
        }
        // iPad 以气泡呈现分享面板，缺少锚点会在呈现时崩溃
        controller.popoverPresentationController?.sourceView = presenter.view
        presenter.presentViewController(controller, animated = true, completion = null)
    }
