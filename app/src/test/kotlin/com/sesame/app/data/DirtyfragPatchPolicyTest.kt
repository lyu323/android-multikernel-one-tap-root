package com.sesame.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DirtyfragPatchPolicyTest {
    @Test
    fun `DirtyFrag cutoff starts in August 2026`() {
        assertFalse(isDirtyfragPatchBlocked("2026-07-31"))
        assertTrue(isDirtyfragPatchBlocked("2026-08-01"))
        assertTrue(isDirtyfragPatchBlocked("2027-01-01"))
    }
}
