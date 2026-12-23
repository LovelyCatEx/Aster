package com.lovelycatv.aster.common

// RFC 4648 Base32 解码，忽略空白、连字符与补位符
object Base32 {
    private const val ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun decode(text: String): ByteArray? {
        val cleaned = text.filterNot { it.isWhitespace() || it == '-' || it == '=' }.uppercase()
        if (cleaned.isEmpty()) return null
        val output = ArrayList<Byte>(cleaned.length * 5 / 8)
        var buffer = 0
        var bitsLeft = 0
        cleaned.forEach { char ->
            val index = ALPHABET.indexOf(char)
            if (index < 0) return null
            buffer = (buffer shl 5) or index
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                output.add(((buffer shr bitsLeft) and 0xFF).toByte())
                buffer = buffer and ((1 shl bitsLeft) - 1)
            }
        }
        return output.toByteArray()
    }
}
