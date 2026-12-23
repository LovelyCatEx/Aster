package com.lovelycatv.aster.crypto

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import platform.CoreCrypto.CCCrypt
import platform.CoreCrypto.kCCAlgorithmAES
import platform.CoreCrypto.kCCEncrypt
import platform.CoreCrypto.kCCOptionPKCS7Padding
import platform.CoreCrypto.kCCSuccess
import platform.posix.size_tVar

@OptIn(ExperimentalForeignApi::class)
actual fun aesCbcEncrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray {
    // PKCS7 填充最多追加一个分组，输出缓冲区预留一个分组
    val output = ByteArray(data.size + 16)
    val input = if (data.isEmpty()) ByteArray(1) else data
    val movedSize = memScoped {
        val moved = alloc<size_tVar>()
        val status = key.usePinned { keyPinned ->
            iv.usePinned { ivPinned ->
                input.usePinned { inputPinned ->
                    output.usePinned { outputPinned ->
                        CCCrypt(
                            op = kCCEncrypt,
                            alg = kCCAlgorithmAES,
                            options = kCCOptionPKCS7Padding,
                            key = keyPinned.addressOf(0),
                            keyLength = key.size.convert(),
                            iv = ivPinned.addressOf(0),
                            dataIn = inputPinned.addressOf(0),
                            dataInLength = data.size.convert(),
                            dataOut = outputPinned.addressOf(0),
                            dataOutAvailable = output.size.convert(),
                            dataOutMoved = moved.ptr,
                        )
                    }
                }
            }
        }
        check(status == kCCSuccess) { "CCCrypt encrypt failed: $status" }
        moved.value.toInt()
    }
    return output.copyOf(movedSize)
}
