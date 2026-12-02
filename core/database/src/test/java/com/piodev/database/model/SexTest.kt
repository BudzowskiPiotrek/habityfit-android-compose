package com.piodev.database.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SexTest {

    @Test
    fun `fromInt maps known values`() {
        assertEquals(Sex.MEN, Sex.fromInt(1))
        assertEquals(Sex.WOMEN, Sex.fromInt(2))
    }

    @Test
    fun `fromInt returns null for unknown values`() {
        assertNull(Sex.fromInt(0))
        assertNull(Sex.fromInt(99))
    }

    @Test
    fun `enum values expose their database code`() {
        assertEquals(1, Sex.MEN.value)
        assertEquals(2, Sex.WOMEN.value)
        assertTrue(Sex.values().isNotEmpty())
    }
}
