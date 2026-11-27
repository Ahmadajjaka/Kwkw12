package com.example

import com.example.utils.FirebaseFingerprintHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirebaseFingerprintHelperTest {

    @Test
    fun digestColonHex_formatsSha1AndSha256InUppercaseColonFormat() {
        val sampleCertBytes = "almamo-test-cert".toByteArray(Charsets.UTF_8)

        val sha1 = FirebaseFingerprintHelper.digestColonHex(sampleCertBytes, "SHA-1")
        val sha256 = FirebaseFingerprintHelper.digestColonHex(sampleCertBytes, "SHA-256")

        assertEquals(20, sha1.split(":").size)
        assertEquals(32, sha256.split(":").size)
        assertTrue(sha1.matches(Regex("^([0-9A-F]{2}:){19}[0-9A-F]{2}$")))
        assertTrue(sha256.matches(Regex("^([0-9A-F]{2}:){31}[0-9A-F]{2}$")))
    }

    @Test
    fun isKnownRegisteredSha1_matchesRegisteredHashesRegardlessOfColonsOrCase() {
        val formatted = "F6:EF:8F:8E:81:4A:57:BB:2A:97:78:16:0D:8F:84:60:74:2B:54:3B"
        val unknown = "AA:BB:CC:DD:EE:FF:00:11:22:33:44:55:66:77:88:99:AA:BB:CC:DD"

        assertTrue(FirebaseFingerprintHelper.isKnownRegisteredSha1(formatted))
        assertFalse(FirebaseFingerprintHelper.isKnownRegisteredSha1(unknown))
    }
}
