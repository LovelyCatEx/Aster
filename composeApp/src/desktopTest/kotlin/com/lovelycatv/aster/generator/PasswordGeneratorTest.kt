package com.lovelycatv.aster.generator

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class PasswordGeneratorTest {
    private val allCharsets = PasswordCharset.entries.toSet()

    @Test
    fun generatesPasswordOfRequestedLength() {
        val spec = PasswordSpec(charsets = allCharsets, length = 24)
        val secret = assertNotNull(PasswordGenerator.generate(spec))
        assertEquals(24, secret.value.length)
        val pool = allCharsets.joinToString("") { charset -> charset.characters }
        assertTrue(secret.value.all { character -> character in pool })
    }

    @Test
    fun returnsNullWithoutCharset() {
        assertNull(PasswordGenerator.generate(PasswordSpec(charsets = emptySet(), length = 16)))
    }

    @Test
    fun excludesAmbiguousCharacters() {
        val spec = PasswordSpec(charsets = allCharsets, length = 64, excludeAmbiguous = true)
        repeat(20) {
            val secret = assertNotNull(PasswordGenerator.generate(spec))
            assertFalse(secret.value.any { character -> character in "0O1lI" }, secret.value)
        }
    }

    @Test
    fun includesEverySelectedCharset() {
        val spec = PasswordSpec(charsets = setOf(PasswordCharset.UPPER, PasswordCharset.DIGIT), length = 12)
        repeat(20) {
            val secret = assertNotNull(PasswordGenerator.generate(spec))
            assertTrue(secret.value.any { character -> character.isDigit() }, secret.value)
            assertTrue(secret.value.any { character -> character.isUpperCase() }, secret.value)
            assertTrue(secret.value.all { character -> character.isLetterOrDigit() }, secret.value)
        }
    }

    @Test
    fun computesEntropyFromPoolSize() {
        val full = assertNotNull(
            PasswordGenerator.generate(PasswordSpec(charsets = allCharsets, length = 16)),
        )
        assertEquals(16 * log2(85), full.entropyBits, 1e-9)

        val upperOnly = assertNotNull(
            PasswordGenerator.generate(
                PasswordSpec(charsets = setOf(PasswordCharset.UPPER), length = 8, excludeAmbiguous = true),
            ),
        )
        assertEquals(8 * log2(24), upperOnly.entropyBits, 1e-9)
    }

    @Test
    fun generatesPassphraseWithRequestedWordCount() {
        val secret = PasswordGenerator.generatePassphrase(PassphraseSpec(wordCount = 5))
        val words = secret.value.split("-")
        assertEquals(5, words.size)
        assertTrue(secret.value.all { character -> character.isLetterOrDigit() || character == '-' }, secret.value)
        assertEquals(5 * log2(256), secret.entropyBits, 1e-9)
    }

    @Test
    fun appendsPassphraseSuffixes() {
        val spec = PassphraseSpec(wordCount = 4, capitalize = true, appendDigits = true, appendSymbol = true)
        repeat(20) {
            val secret = PasswordGenerator.generatePassphrase(spec)
            val parts = secret.value.split("-")
            assertEquals(5, parts.size, secret.value)
            assertTrue(parts.take(4).all { word -> word.first().isUpperCase() && word.drop(1).all(Char::isLowerCase) })
            val suffix = parts[4]
            assertEquals(3, suffix.length, secret.value)
            assertTrue(suffix.take(2).all(Char::isDigit), secret.value)
            assertTrue(suffix.last() in "!@#$%&*?", secret.value)
            assertEquals(4 * log2(256) + log2(90) + log2(8), secret.entropyBits, 1e-9)
        }
    }

    @Test
    fun mapsEntropyToStrengthLevels() {
        assertEquals(PasswordStrength.WEAK, PasswordStrength.of(0.0))
        assertEquals(PasswordStrength.WEAK, PasswordStrength.of(39.99))
        assertEquals(PasswordStrength.FAIR, PasswordStrength.of(40.0))
        assertEquals(PasswordStrength.FAIR, PasswordStrength.of(59.99))
        assertEquals(PasswordStrength.MEDIUM, PasswordStrength.of(60.0))
        assertEquals(PasswordStrength.MEDIUM, PasswordStrength.of(84.99))
        assertEquals(PasswordStrength.STRONG, PasswordStrength.of(85.0))
    }

    private fun log2(value: Int): Double = kotlin.math.ln(value.toDouble()) / kotlin.math.ln(2.0)
}
