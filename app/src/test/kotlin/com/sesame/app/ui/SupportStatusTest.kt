package com.sesame.app.ui

import com.sesame.app.domain.model.ShizukuStatus
import com.sesame.app.data.SharkExploits
import com.sesame.app.data.profile.Timer98260
import com.sesame.app.ui.state.SessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportStatusTest {
    private fun state(
        hasProfile: Boolean = true,
        importedProfilePresent: Boolean = false,
        profileInvalid: Boolean = false,
        shizukuEnabled: Boolean = false,
        shizuku: ShizukuStatus = ShizukuStatus.NOT_REQUIRED,
        shizukuInstalled: Boolean = true,
    ) = SessionState(
        support = SessionState.SupportState(
            hasProfile = hasProfile,
            importedProfilePresent = importedProfilePresent,
            profileInvalid = profileInvalid,
        ),
        access = SessionState.AccessState(
            shizukuEnabled = shizukuEnabled,
            shizukuStatus = shizuku,
            shizukuInstalled = shizukuInstalled,
        ),
    )

    @Test
    fun `a resolved profile is Ready`() {
        assertEquals(SupportStatus.Ready, supportStatusOf(state()))
    }

    @Test
    fun `nothing loaded is Missing`() {
        assertEquals(SupportStatus.Missing, supportStatusOf(state(hasProfile = false)))
    }

    @Test
    fun `Shizuku enabled but not ready is AccessPending`() {
        val status = supportStatusOf(
            state(shizukuEnabled = true, shizuku = ShizukuStatus.NOT_RUNNING),
        )
        assertEquals(SupportStatus.AccessPending(ShizukuStatus.NOT_RUNNING, installed = true), status)
    }

    @Test
    fun `AccessPending carries a missing manager`() {
        val status = supportStatusOf(
            state(
                shizukuEnabled = true,
                shizuku = ShizukuStatus.NOT_RUNNING,
                shizukuInstalled = false,
            ),
        )
        assertEquals(SupportStatus.AccessPending(ShizukuStatus.NOT_RUNNING, installed = false), status)
    }

    @Test
    fun `Shizuku ready stays Ready`() {
        assertEquals(
            SupportStatus.Ready,
            supportStatusOf(state(shizukuEnabled = true, shizuku = ShizukuStatus.READY)),
        )
    }

    @Test
    fun `no profile outranks Shizuku`() {
        assertEquals(
            SupportStatus.Missing,
            supportStatusOf(
                state(hasProfile = false, shizukuEnabled = true, shizuku = ShizukuStatus.NOT_RUNNING),
            ),
        )
    }

    @Test
    fun `an unusable imported copy is named, not Missing`() {
        assertEquals(
            SupportStatus.SelectionUnusable,
            supportStatusOf(state(hasProfile = false, importedProfilePresent = true)),
        )
    }

    @Test
    fun `an imported copy that only fails validation is named too`() {
        assertEquals(
            SupportStatus.SelectionUnusable,
            supportStatusOf(state(profileInvalid = true, importedProfilePresent = true)),
        )
    }

    @Test
    fun `a healthy imported copy stays Ready`() {
        assertEquals(
            SupportStatus.Ready,
            supportStatusOf(state(hasProfile = true, importedProfilePresent = true)),
        )
    }

    @Test
    fun `the unusable selection outranks Shizuku`() {
        assertEquals(
            SupportStatus.SelectionUnusable,
            supportStatusOf(
                state(
                    hasProfile = false,
                    importedProfilePresent = true,
                    shizukuEnabled = true,
                    shizuku = ShizukuStatus.NOT_RUNNING,
                ),
            ),
        )
    }

    @Test
    fun `timer route requires Shizuku even when toggle is off`() {
        val status = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_RUNNING,
            shizukuInstalled = true,
            selectedRoute = Timer98260.BLOCK_KEY,
            securityPatch = "2026-07-05",
        )
        assertEquals(SupportStatus.AccessPending(ShizukuStatus.NOT_RUNNING, installed = true), status)
    }

    @Test
    fun `DirtyFrag blocks August patch while other methods have no date cutoff`() {
        val dfBlocked = supportStatusOf(
            hasProfile = false,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            kernelRelease = "6.6.100-android15-test",
            securityPatch = "2026-08-01",
        )
        assertEquals(SupportStatus.SecurityPatchUnsupported("2026-08-01", cutoffMonth = 8), dfBlocked)

        val glAugAllowed = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            securityPatch = "2026-08-05",
        )
        assertEquals(SupportStatus.Ready, glAugAllowed)

        val glSepAllowed = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            securityPatch = "2026-09-01",
        )
        assertEquals(SupportStatus.Ready, glSepAllowed)

        val sharkRelease = SharkExploits.supportedReleases.first()
        val sharkNov = supportStatusOf(
            hasProfile = false,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.READY,
            shizukuInstalled = true,
            kernelRelease = sharkRelease,
            securityPatch = "2026-11-05",
        )
        assertTrue(sharkNov is SupportStatus.SharkReady)

        val sharkDec = supportStatusOf(
            hasProfile = false,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.READY,
            shizukuInstalled = true,
            kernelRelease = sharkRelease,
            securityPatch = "2026-12-01",
        )
        assertTrue(sharkDec is SupportStatus.SharkReady)

        val timerFuture = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.READY,
            shizukuInstalled = true,
            selectedRoute = Timer98260.BLOCK_KEY,
            securityPatch = "2027-01-01",
        )
        assertEquals(SupportStatus.Ready, timerFuture)
    }

    @Test
    fun `kernel version floor blocks patched DirtyFrag and GhostLock kernels`() {
        val dfPatched = supportStatusOf(
            hasProfile = false,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            kernelRelease = "6.6.138-android15-8-test",
            securityPatch = "2026-07-05",
        )
        assertEquals(
            SupportStatus.KernelVersionUnsupported("6.6.138-android15-8-test", "6.6.138"),
            dfPatched,
        )

        val glPatched = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            kernelRelease = "6.12.86-android16-5-test",
            securityPatch = "2026-08-05",
        )
        assertEquals(
            SupportStatus.KernelVersionUnsupported("6.12.86-android16-5-test", "6.12.86"),
            glPatched,
        )
    }

    @Test
    fun `timer route is not checked against Shark kernel floors`() {
        val status = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.READY,
            shizukuInstalled = true,
            kernelRelease = "6.6.158-android15-test",
            selectedRoute = Timer98260.BLOCK_KEY,
            securityPatch = "2027-01-01",
        )
        assertEquals(SupportStatus.Ready, status)
    }

    @Test
    fun `Kirin processors are blocked while Snapdragon stays Ready`() {
        val kirin = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            socName = "HiSilicon Kirin 9000S",
            securityPatch = "2026-07-05",
        )
        assertEquals(SupportStatus.SocUnsupported("HiSilicon Kirin 9000S"), kirin)

        val kirinBoard = supportStatusOf(
            hasProfile = false,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            kernelRelease = "5.10.100-android12",
            socName = "unknown",
            hardware = "kirin990",
            securityPatch = "2026-07-05",
        )
        assertEquals(SupportStatus.SocUnsupported("kirin990"), kirinBoard)

        val snapdragon = supportStatusOf(
            hasProfile = true,
            importedUnusable = false,
            shizukuEnabled = false,
            shizukuStatus = ShizukuStatus.NOT_REQUIRED,
            shizukuInstalled = false,
            socName = "Qualcomm SM8650",
            securityPatch = "2026-07-05",
        )
        assertEquals(SupportStatus.Ready, snapdragon)
    }
}
