package com.lovelycatv.aster.otp

// 解析 otpauth://totp/<label>?secret=... 形式的导入 URI
object OtpAuthUriParser {
    private const val PREFIX = "otpauth://totp/"

    fun parse(raw: String): OtpAuthUri? {
        val uri = raw.trim()
        if (!uri.startsWith(PREFIX, ignoreCase = true)) return null
        val body = uri.substring(PREFIX.length)
        val label = percentDecode(body.substringBefore('?')).trim()
        val query = body.substringAfter('?', "")
        val params = query.split('&')
            .filter { it.isNotBlank() }
            .associate { pair ->
                val key = percentDecode(pair.substringBefore('='))
                val value = percentDecode(pair.substringAfter('=', ""))
                key to value
            }
        val secret = params["secret"]?.takeIf { it.isNotBlank() } ?: return null
        val labelIssuer = label.substringBefore(':', "").takeIf { it.isNotBlank() }
        val labelAccount = if (label.contains(':')) label.substringAfter(':').trim() else label
        return OtpAuthUri(
            issuer = params["issuer"]?.takeIf { it.isNotBlank() } ?: labelIssuer,
            account = labelAccount.takeIf { it.isNotBlank() },
            secret = secret,
            algorithm = params["algorithm"]?.lowercase()?.takeIf { it in SUPPORTED_ALGORITHMS },
            digits = params["digits"]?.toIntOrNull()?.takeIf { it in 6..8 },
            period = params["period"]?.toIntOrNull()?.takeIf { it > 0 },
        )
    }

    private val SUPPORTED_ALGORITHMS = setOf("sha1", "sha256", "sha512")

    private fun percentDecode(text: String): String {
        if (!text.contains('%')) return text
        val bytes = ArrayList<Byte>(text.length)
        var index = 0
        while (index < text.length) {
            val char = text[index]
            if (char == '%' && index + 2 < text.length) {
                val hex = text.substring(index + 1, index + 3).toIntOrNull(16)
                if (hex != null) {
                    bytes.add(hex.toByte())
                    index += 3
                    continue
                }
            }
            bytes.addAll(char.toString().encodeToByteArray().toList())
            index += 1
        }
        return bytes.toByteArray().decodeToString()
    }
}
