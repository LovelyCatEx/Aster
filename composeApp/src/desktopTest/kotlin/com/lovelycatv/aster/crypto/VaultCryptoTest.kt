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
    fun passwordWrapperFillsEveryField() {
        val wrapper = VaultCrypto.createPasswordWrapper("p@ssw0rd", VaultCrypto.generateDataKey())

        assertEquals(600000, wrapper.iterations)
        assertTrue(wrapper.salt.isNotEmpty())
        assertTrue(wrapper.iv.isNotEmpty())
        assertTrue(wrapper.ciphertext.isNotEmpty())
        assertTrue(wrapper.mac.isNotEmpty())
    }

    @Test
    fun wrongPasswordReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("right", VaultCrypto.generateDataKey())
        assertNull(VaultCrypto.unwrapPasswordWrapper("wrong", wrapper))
    }

    @Test
    fun tamperedPasswordWrapperReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("password", VaultCrypto.generateDataKey())

        assertNull(
            VaultCrypto.unwrapPasswordWrapper(
                "password",
                wrapper.copy(ciphertext = flipBase64Char(wrapper.ciphertext)),
            ),
        )
        assertNull(
            VaultCrypto.unwrapPasswordWrapper(
                "password",
                wrapper.copy(mac = flipBase64Char(wrapper.mac)),
            ),
        )
        assertNull(
            VaultCrypto.unwrapPasswordWrapper(
                "password",
                wrapper.copy(iv = flipBase64Char(wrapper.iv)),
            ),
        )
    }

    @Test
    fun malformedPasswordWrapperReturnsNull() {
        val wrapper = VaultCrypto.createPasswordWrapper("password", VaultCrypto.generateDataKey())

        assertNull(VaultCrypto.unwrapPasswordWrapper("password", wrapper.copy(iterations = 0)))
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", wrapper.copy(salt = "!!!")))
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", wrapper.copy(iv = "")))
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", wrapper.copy(ciphertext = "")))
        assertNull(VaultCrypto.unwrapPasswordWrapper("password", wrapper.copy(mac = "")))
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
    fun fieldCiphertextFillsEveryField() {
        val encoded = VaultCrypto.encryptField(VaultCrypto.generateDataKey(), "value")

        assertTrue(encoded.iv.isNotEmpty())
        assertTrue(encoded.ciphertext.isNotEmpty())
        assertTrue(encoded.mac.isNotEmpty())
    }

    @Test
    fun tamperedFieldCiphertextReturnsNull() {
        val dataKey = VaultCrypto.generateDataKey()
        val encoded = VaultCrypto.encryptField(dataKey, "value")

        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(ciphertext = flipBase64Char(encoded.ciphertext))))
        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(mac = flipBase64Char(encoded.mac))))
        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(iv = flipBase64Char(encoded.iv))))
    }

    @Test
    fun fieldDecryptionWithWrongKeyReturnsNull() {
        val encoded = VaultCrypto.encryptField(VaultCrypto.generateDataKey(), "value")
        assertNull(VaultCrypto.decryptField(VaultCrypto.generateDataKey(), encoded))
    }

    @Test
    fun malformedFieldCiphertextReturnsNull() {
        val dataKey = VaultCrypto.generateDataKey()
        val encoded = VaultCrypto.encryptField(dataKey, "value")

        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(iv = "")))
        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(ciphertext = "!!!")))
        assertNull(VaultCrypto.decryptField(dataKey, encoded.copy(mac = "!!!")))
        assertNull(VaultCrypto.decryptField(dataKey, EncryptedValue(iv = "", ciphertext = "", mac = "")))
    }

    // 改写 Base64 段的首字符，使解码后的字节发生变化
    private fun flipBase64Char(segment: String): String {
        val replacement = if (segment[0] == 'A') 'B' else 'A'
        return replacement + segment.substring(1)
    }
}
