package com.lovelycatv.aster.backup

import kotlinx.coroutines.suspendCancellableCoroutine
import platform.UIKit.*
import kotlin.coroutines.resume

actual suspend fun pickBackupFile(): String? =
    suspendCancellableCoroutine { continuation ->
        val presenter = IosBackupDocumentDelegate.presenter()
        if (presenter == null) {
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        val picker = UIDocumentPickerViewController(
            documentTypes = listOf("public.data"),
            inMode = UIDocumentPickerMode.UIDocumentPickerModeOpen,
        )
        val delegate = IosBackupDocumentDelegate { text ->
            if (continuation.isActive) continuation.resume(text)
        }
        IosBackupDocumentDelegate.attach(picker, delegate)
        presenter.presentViewController(picker, animated = true, completion = null)
    }
