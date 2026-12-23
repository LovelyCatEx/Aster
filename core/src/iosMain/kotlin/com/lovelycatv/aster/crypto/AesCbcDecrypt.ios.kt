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
import platform.CoreCrypto.kCCDecrypt
import platform.CoreCrypto.kCCOptionPKCS7Padding
import platform.CoreCrypto.kCCSuccess
import platform.posix.size_tVar

@OptIn(ExperimentalForeignApi::class)
actual fun aesCbcDecrypt(key: ByteArray, iv: ByteArray, data: ByteArray): ByteArray? {
    if (data.isEmpty() || data.size % 16 != 0) return null
    val output = ByteArray(data.size)
    val movedSize = memScoped {
        val moved = alloc<size_tVar>()
        val status = key.usePinned { keyPinned ->
            iv.usePinned { ivPinned ->
                data.usePinned { dataPinned ->
                    output.usePinned { outputPinned ->
                        CCCrypt(
                            op = kCCDecrypt,
                            alg = kCCAlgorithmAES,
                            options = kCCOptionPKCS7Padding,
                            key = keyPinned.addressOf(0),
                            keyLength = key.size.convert(),
                            iv = ivPinned.addressOf(0),
                            dataIn = dataPinned.addressOf(0),
                            dataInLength = data.size.convert(),
                            dataOut = outputPinned.addressOf(0),
                            dataOutAvailable = output.size.convert(),
                            dataOutMoved = moved.ptr,
                        )
                    }
                }
            }
        }
        if (status != kCCSuccess) return null
        moved.value.toInt()
    }
    return output.copyOf(movedSize)
}
