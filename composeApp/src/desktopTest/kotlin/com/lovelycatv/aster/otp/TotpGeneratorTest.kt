package com.lovelycatv.aster.otp

import com.lovelycatv.aster.common.Base32
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TotpGeneratorTest {
    private val sha1Secret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"
    private val sha256Secret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZA"
    private val sha512Secret =
        "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQGEZDGNA"

    @Test
    fun matchesRfc6238Sha1Vectors() {
        val spec = TotpSpec(secret = sha1Secret, algorithm = TotpAlgorithm.SHA1, digits = 8)
        val expected = mapOf(
            59L to "94287082",
            1111111109L to "07081804",
            1111111111L to "14050471",
            1234567890L to "89005924",
            2000000000L to "69279037",
            20000000000L to "65353130",
        )
        expected.forEach { (time, code) ->
            assertEquals(code, TotpGenerator.generate(spec, time)?.code, "T=$time")
        }
    }

    @Test
    fun matchesRfc6238Sha256AndSha512Vectors() {
        val sha256 = TotpSpec(secret = sha256Secret, algorithm = TotpAlgorithm.SHA256, digits = 8)
        val sha512 = TotpSpec(secret = sha512Secret, algorithm = TotpAlgorithm.SHA512, digits = 8)
        assertEquals("46119246", TotpGenerator.generate(sha256, 59L)?.code)
        assertEquals("91819424", TotpGenerator.generate(sha256, 1234567890L)?.code)
        assertEquals("90693936", TotpGenerator.generate(sha512, 59L)?.code)
        assertEquals("93441116", TotpGenerator.generate(sha512, 1234567890L)?.code)
    }

    @Test
    fun defaultsToSixDigitsAndReportsRemainingSeconds() {
        val spec = TotpSpec(secret = sha1Secret)
        val code = TotpGenerator.generate(spec, 59L)
        assertEquals("287082", code?.code)
        assertEquals(1, code?.remainingSeconds)
        assertEquals(30, TotpGenerator.generate(spec, 60L)?.remainingSeconds)
    }

    @Test
    fun rejectsInvalidSecret() {
        assertNull(TotpGenerator.generate(TotpSpec(secret = "not base32!"), 59L))
        assertNull(TotpGenerator.generate(TotpSpec(secret = ""), 59L))
        assertNull(Base32.decode("0189"))
    }

    @Test
    fun parsesOtpAuthUri() {
        val uri = OtpAuthUriParser.parse(
            "otpauth://totp/GitHub%3Aalex?secret=$sha1Secret&issuer=GitHub&algorithm=SHA256&digits=8&period=60",
        )
        assertEquals("GitHub", uri?.issuer)
        assertEquals("alex", uri?.account)
        assertEquals(sha1Secret, uri?.secret)
        assertEquals("sha256", uri?.algorithm)
        assertEquals(8, uri?.digits)
        assertEquals(60, uri?.period)
    }

    @Test
    fun parsesOtpAuthUriLabelWithoutIssuerParameter() {
        val uri = OtpAuthUriParser.parse("otpauth://totp/ACME%20Co:john.doe@example.com?secret=$sha1Secret")
        assertEquals("ACME Co", uri?.issuer)
        assertEquals("john.doe@example.com", uri?.account)
        assertNull(uri?.algorithm)
        assertNull(uri?.digits)
        assertNull(uri?.period)
    }

    @Test
    fun validatesTotpSecret() {
        assertTrue(TotpSecret.isValid(sha1Secret))
        assertTrue(TotpSecret.isValid("gezd gnbv gy3t qojq gezd gnbv gy3t qojq"))
        assertFalse(TotpSecret.isValid(""))
        assertFalse(TotpSecret.isValid("1234567890"))
        assertFalse(TotpSecret.isValid("otpauth://totp/account?secret=$sha1Secret"))
    }

    @Test
    fun rejectsUriWithoutSecret() {
        assertNull(OtpAuthUriParser.parse("otpauth://totp/account?issuer=GitHub"))
        assertNull(OtpAuthUriParser.parse("$sha1Secret"))
    }
}
