package com.lovelycatv.aster.crypto

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VaultCryptoTest {
    @Test
    fun passwordWrapperRoundTrip() {
        val dataKey = VaultCrypto.generateDataKey()
        assertEquals(32, dataKey.size)

        val wrapper = VaultCrypto.createPasswordWrapper("correct horse", dataKey)
        assertContentEquals(dataKey, VaultCrypto.unwrapPasswordWrapper("correct horse", wrapper))
    }

    @Test
    fun passwordWrapperUsesDocumentedFormat() {
        val wrapper = VaultCrypto.createPasswordWrapper("p@ssw0rd", VaultCrypto.generateDataKey())
        val parts = wrapper.split("|")

        assertEquals(7, parts.size)
        assertEquals("V1", parts[0])
        assertEquals("pbkdf2-sha256", parts[1])
        assertEquals("600000", parts[2])
        assertTrue(parts.drop(3).all { it.isNotEmpty() })
    }

    @Test
    fun wrongPasswordReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("right", VaultCrypto.generateDataKey())
        assertNull(VaultCrypto.unwrapPasswordWrapper("wrong", wrapper))
    }

    @Test
    fun tamperedPasswordWrapperReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("password", VaultCrypto.generateDataKey())
        val parts = wrapper.split("|")

        val tamperedCiphertext = parts.toMutableList().also { it[5] = flipBase64Char(it[5]) }
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", tamperedCiphertext.joinToString("|")))

        val tamperedMac = parts.toMutableList().also { it[6] = flipBase64Char(it[6]) }
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", tamperedMac.joinToString("|")))
    }

    @Test
    fun unknownPasswordWrapperVersionReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("password", VaultCrypto.generateDataKey())
        val parts = wrapper.split("|")

        val unknownVersion = parts.toMutableList().also { it[0] = "V9" }.joinToString("|")
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", unknownVersion))

        val unknownKdf = parts.toMutableList().also { it[1] = "scrypt" }.joinToString("|")
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", unknownKdf))

        assertNull(VaultCrypto.unwrapPasswordWrapper("password", parts.take(6).joinToString("|")))
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", ""))
    }

    @Test
    fun fieldRoundTrip() {
        val dataKey = VaultCrypto.generateDataKey()
        val plaintext = "hunter2-密码-🔐"

        val encoded = VaultCrypto.encryptField(dataKey, plaintext)
        assertEquals(plaintext, VaultCrypto.decryptField(dataKey, encoded))
    }

    @Test
    fun fieldEncryptionUsesRandomIv() {
        val dataKey = VaultCrypto.generateDataKey()
        val first = VaultCrypto.encryptField(dataKey, "same plaintext")
        val second = VaultCrypto.encryptField(dataKey, "same plaintext")

        assertNotEquals(first, second)
        assertEquals("same plaintext", VaultCrypto.decryptField(dataKey, first))
        assertEquals("same plaintext", VaultCrypto.decryptField(dataKey, second))
    }

    @Test
    fun fieldCiphertextUsesDocumentedFormat() {
        val encoded = VaultCrypto.encryptField(VaultCrypto.generateDataKey(), "value")
        val parts = encoded.split("|")

        assertEquals(4, parts.size)
        assertEquals("V2", parts[0])
        assertTrue(parts.drop(1).all { it.isNotEmpty() })
    }

    @Test
    fun tamperedFieldCiphertextReturnsNull() {
        val dataKey = VaultCrypto.generateDataKey()
        val encoded = VaultCrypto.encryptField(dataKey, "value")
        val parts = encoded.split("|")

        val tamperedCiphertext = parts.toMutableList().also { it[2] = flipBase64Char(it[2]) }
        assertNull(VaultCrypto.decryptField(dataKey, tamperedCiphertext.joinToString("|")))

        val tamperedMac = parts.toMutableList().also { it[3] = flipBase64Char(it[3]) }
        assertNull(VaultCrypto.decryptField(dataKey, tamperedMac.joinToString("|")))
    }

    @Test
    fun fieldDecryptionWithWrongKeyReturnsNull() {
        val encoded = VaultCrypto.encryptField(VaultCrypto.generateDataKey(), "value")
        assertNull(VaultCrypto.decryptField(VaultCrypto.generateDataKey(), encoded))
    }

    @Test
    fun unknownFieldVersionReturnsNull() {
        val dataKey = VaultCrypto.generateDataKey()
        val parts = VaultCrypto.encryptField(dataKey, "value").split("|")

        val unknownVersion = parts.toMutableList().also { it[0] = "V1" }.joinToString("|")
        assertNull(VaultCrypto.decryptField(dataKey, unknownVersion))
        assertNull(VaultCrypto.decryptField(dataKey, parts.take(3).joinToString("|")))
        assertNull(VaultCrypto.decryptField(dataKey, ""))
        assertNull(VaultCrypto.decryptField(dataKey, "V2|!!!|!!!|!!!"))
    }

    // 改写 Base64 段的首字符，使解码后的字节发生变化
    private fun flipBase64Char(segment: String): String {
        val replacement = if (segment[0] == 'A') 'B' else 'A'
        return replacement + segment.substring(1)
    }
}
