package com.sesame.app.shizuku

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShizukuUidTest {
    @Test
    fun `shell is accepted by both checks and root only when explicitly allowed`() {
        assertTrue(shizukuUidAllowed(2000, allowRoot = false))
        assertTrue(shizukuUidAllowed(2000, allowRoot = true))
        assertFalse(shizukuUidAllowed(0, allowRoot = false))
        assertTrue(shizukuUidAllowed(0, allowRoot = true))
        assertFalse(shizukuUidAllowed(10000, allowRoot = true))
    }
}
