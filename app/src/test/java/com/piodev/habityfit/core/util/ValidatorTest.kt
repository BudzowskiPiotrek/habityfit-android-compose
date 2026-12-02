package com.piodev.habityfit.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorTest {

    @Test
    fun testValidateFormatDouble() {
        assertTrue(validateFormatDouble("", 10.0))
        assertTrue(validateFormatDouble("5.5", 10.0))
        assertTrue(validateFormatDouble("10", 10.0))
        assertFalse(validateFormatDouble("10.1", 10.0))
        assertFalse(validateFormatDouble("5.5.5", 10.0))
        assertFalse(validateFormatDouble("abc", 10.0))
    }

    @Test
    fun testValidateFormatInt() {
        assertTrue(validateFormatInt("", 10))
        assertTrue(validateFormatInt("5", 10))
        assertTrue(validateFormatInt("10", 10))
        assertFalse(validateFormatInt("11", 10))
        assertFalse(validateFormatInt("5a", 10))
    }

    @Test
    fun testNormalizeInt() {
        org.junit.Assert.assertEquals("5", normalizeInt("5", 0, 10))
        org.junit.Assert.assertEquals("10", normalizeInt("15", 0, 10))
        org.junit.Assert.assertEquals("0", normalizeInt("-5", 0, 10))
        org.junit.Assert.assertEquals("", normalizeInt("   ", 0, 10))
    }

    @Test
    fun testNormalizeDouble() {
        org.junit.Assert.assertEquals("5.5", normalizeDouble("5.5", 0.0, 10.0))
        org.junit.Assert.assertEquals("10.0", normalizeDouble("15.0", 0.0, 10.0))
        org.junit.Assert.assertEquals("0.0", normalizeDouble("-1.0", 0.0, 10.0))
        org.junit.Assert.assertEquals("", normalizeDouble("", 0.0, 10.0))
    }

    @Test
    fun testLimitTextLength() {
        org.junit.Assert.assertEquals("abc", limitTextLength("abcdef", 3))
        org.junit.Assert.assertEquals("abc", limitTextLength("abc", 3))
    }
}
