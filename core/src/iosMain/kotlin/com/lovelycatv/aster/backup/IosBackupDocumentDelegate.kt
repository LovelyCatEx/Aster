package com.lovelycatv.aster.backup

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.create
import platform.UIKit.*
import platform.darwin.NSObject
import platform.posix.memcpy

/**
 * 系统文档选择器的结果代理，读取选中文件的文本并交回调用方。
 */
@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
internal class IosBackupDocumentDelegate(
    private val onResult: (String?) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        val text = url?.let(::readText)

        // 1. 关闭选择器
        controller.dismissViewControllerAnimated(true, completion = null)

        // 2. 交出文本并解除静态强引用
        finish(text)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        // 1. 关闭选择器
        controller.dismissViewControllerAnimated(true, completion = null)

        // 2. 以空结果结束
        finish(null)
    }

    // 选中文件位于安全作用域外，读取前后须成对开启与结束访问
    private fun readText(url: NSURL): String? {
        val accessing = url.startAccessingSecurityScopedResource()
        return try {
            val data = NSData.create(contentsOfURL = url) ?: return null
            val size = data.length.toInt()
            val bytes = ByteArray(size)
            if (size > 0) {
                bytes.usePinned { pinned -> memcpy(pinned.addressOf(0), data.bytes, data.length) }
            }
            bytes.decodeToString()
        } finally {
            if (accessing) url.stopAccessingSecurityScopedResource()
        }
    }

    // 选择器的 delegate 为弱引用，结果回调后须解除静态强引用
    private fun finish(text: String?) {
        if (Active.delegate === this) Active.delegate = null
        onResult(text)
    }

    // K/N 不允许 ObjC 类型的伴生对象持有字段，强引用寄存于嵌套对象
    private object Active {
        var delegate: IosBackupDocumentDelegate? = null
    }

    companion object {
        // 选择器的 delegate 为弱引用，此处持有强引用以免代理被提前回收
        fun attach(picker: UIDocumentPickerViewController, delegate: IosBackupDocumentDelegate) {
            Active.delegate = delegate
            picker.delegate = delegate
        }

        // 从当前窗口的根控制器沿模态呈现链取最上层控制器
        fun presenter(): UIViewController? {
            val application = UIApplication.sharedApplication
            val window = application.keyWindow
                ?: application.windows.firstOrNull() as? UIWindow
            var controller = window?.rootViewController
            while (controller?.presentedViewController != null) {
                controller = controller.presentedViewController
            }
            return controller
        }
    }
}
