package com.piodev.habityfit.core.config

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LimitsConfigTest {

    @Test
    fun testEmailRegex() {
        assertTrue(LimitsConfig.EMAIL_REGEX.matches("test@example.com"))
        assertTrue(LimitsConfig.EMAIL_REGEX.matches("user.name+tag@sub.domain.org"))
        assertFalse(LimitsConfig.EMAIL_REGEX.matches("invalid-email"))
        assertFalse(LimitsConfig.EMAIL_REGEX.matches("test@"))
    }

    @Test
    fun testPasswordRegex() {
        assertTrue(LimitsConfig.PASSWORD_REGEX.matches("ValidPassword123"))
        assertFalse(LimitsConfig.PASSWORD_REGEX.matches("short1A")) // too short
        assertFalse(LimitsConfig.PASSWORD_REGEX.matches("alllowercasepassword1")) // no uppercase
        assertFalse(LimitsConfig.PASSWORD_REGEX.matches("NoNumberPassword")) // no digit
    }

    @Test
    fun testGuidRegex() {
        assertTrue(LimitsConfig.GUID_REGEX.matches("123e4567-e89b-12d3-a456-426614174000"))
        assertFalse(LimitsConfig.GUID_REGEX.matches("invalid-guid"))
    }
}
