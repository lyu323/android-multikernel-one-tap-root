package com.sesame.app.ui

import android.os.Build
import com.sesame.app.data.DirtyfragStandalone
import com.sesame.app.data.isDirtyfragPatchBlocked
import com.sesame.app.data.SharkExploits
import com.sesame.app.domain.model.ShizukuStatus
import com.sesame.app.data.profile.Timer98260
import com.sesame.app.ui.state.SessionState

/**
 * The support verdict: a profile exists (builtin or imported), a profile
 * exists but access is not ready, nothing exists — or a stored imported
 * profile exists but no longer resolves (2026-11-25).
 *
 * The last one is the upgrade-path state: a copy imported under an older build
 * (schema, validation rule, device identity, or the running kernel itself) is
 * kept but refused. The resolver still never falls back to the bundle on its
 * own — the selection is the user's statement — so the verdict names it and
 * the only action is removing the import; whether to generate or re-import
 * afterwards is the next, separate choice.
 */
sealed interface SupportStatus {
    data object Ready : SupportStatus
    data class SecurityPatchUnsupported(val patchDate: String, val cutoffMonth: Int = 8) : SupportStatus
    data class KernelVersionUnsupported(val kernelRelease: String, val fixedVersion: String) : SupportStatus
    data class SocUnsupported(val socName: String) : SupportStatus
    data class SharkReady(val label: String, val libName: String) : SupportStatus
    data class DirtyFragReady(val kmi: String) : SupportStatus
    data class AccessPending(
        val status: ShizukuStatus,
        /** False when the manager package itself is absent (NOT_RUNNING folds it). */
        val installed: Boolean = true,
    ) : SupportStatus
    data object Missing : SupportStatus
    data object SelectionUnusable : SupportStatus
}

/** The module chain's missing link, in the order the run checks it. */
internal enum class ModuleBlocker { NotBundled, AssetMissing, ManagerMissing }

/**
 * The module chain is bundle-only: its profile must be the bundled one, its
 * `.ko` must match the declared hash, and the root script must find a
 * manager of either family to hand off to. Null when the chain can run, or when no module profile is
 * active.
 */
internal fun moduleBlockerOf(state: SessionState): ModuleBlocker? {
    if (state.support.module == null) return null
    return when {
        state.support.layers?.bundledAuthoritative != true -> ModuleBlocker.NotBundled
        !state.support.moduleAssetVerified -> ModuleBlocker.AssetMissing
        state.support.moduleManager == null -> ModuleBlocker.ManagerMissing
        else -> null
    }
}

internal fun isKirinSoc(
    socName: String,
    hardware: String = Build.HARDWARE.orEmpty(),
    board: String = Build.BOARD.orEmpty(),
): Boolean {
    val combined = "$socName $hardware $board".lowercase()
    return combined.contains("kirin") ||
        combined.contains("hisilicon") ||
        Regex("\\bhi(?:36|37|62|90|91|99)\\d{2}").containsMatchIn(combined)
}

internal enum class ExploitFamily { GHOSTLOCK, DIRTYFRAG, SHARK }

internal fun fixedKernelFloorFor(kernelRelease: String, family: ExploitFamily): String? {
    val m = Regex("^(\\d+)\\.(\\d+)\\.(\\d+)").find(kernelRelease.trim()) ?: return null
    val major = m.groupValues[1].toIntOrNull() ?: return null
    val minor = m.groupValues[2].toIntOrNull() ?: return null
    val patch = m.groupValues[3].toIntOrNull() ?: return null
    val minFixed = when (family) {
        ExploitFamily.DIRTYFRAG -> when (major to minor) {
            5 to 10 -> 255
            5 to 15 -> 205
            6 to 1 -> 171
            6 to 6 -> 138
            6 to 12 -> 87
            6 to 18 -> 28
            7 to 0 -> 5
            else -> null
        }
        ExploitFamily.GHOSTLOCK -> when (major to minor) {
            5 to 10 -> 261
            5 to 15 -> 212
            6 to 1 -> 175
            6 to 6 -> 140
            6 to 12 -> 86
            6 to 18 -> 27
            7 to 0 -> 4
            else -> null
        }
        ExploitFamily.SHARK -> when (major to minor) {
            6 to 1 -> 191
            6 to 6 -> 158
            6 to 12 -> 112
            6 to 18 -> 54
            7 to 2 -> 8
            else -> null
        }
    } ?: return null
    return if (patch >= minFixed) "$major.$minor.$minFixed" else null
}

internal fun supportStatusOf(state: SessionState): SupportStatus = supportStatusOf(
    hasProfile = state.support.hasProfile,
    importedUnusable = state.support.importedProfilePresent &&
        (!state.support.hasProfile || state.support.profileInvalid),
    shizukuEnabled = state.access.shizukuEnabled,
    shizukuStatus = state.access.shizukuStatus,
    shizukuInstalled = state.access.shizukuInstalled,
    kernelRelease = state.device.kernelRelease,
    selectedRoute = state.support.selectedRoute,
    socName = state.device.socName,
)

internal fun supportStatusOf(
    hasProfile: Boolean,
    importedUnusable: Boolean,
    shizukuEnabled: Boolean,
    shizukuStatus: ShizukuStatus,
    shizukuInstalled: Boolean,
    kernelRelease: String = "",
    selectedRoute: String? = null,
    socName: String = "",
    securityPatch: String? = Build.VERSION.SECURITY_PATCH,
    hardware: String = Build.HARDWARE.orEmpty(),
    board: String = Build.BOARD.orEmpty(),
): SupportStatus {
    if (isKirinSoc(socName, hardware, board)) {
        val label = socName.takeIf { it.isNotBlank() && it != "unknown" }
            ?: hardware.ifBlank { "Kirin" }
        return SupportStatus.SocUnsupported(label)
    }
    val shark = if (!hasProfile) SharkExploits.match(kernelRelease) else null
    val dfKmi = if (!hasProfile && shark == null) DirtyfragStandalone.matchKmi(kernelRelease) else null
    val family = when {
        hasProfile -> if (selectedRoute == Timer98260.BLOCK_KEY) null else ExploitFamily.GHOSTLOCK
        shark != null -> ExploitFamily.SHARK
        dfKmi != null -> ExploitFamily.DIRTYFRAG
        else -> null
    }
    if (family != null) {
        val fixedFloor = fixedKernelFloorFor(kernelRelease, family)
        if (fixedFloor != null) {
            return SupportStatus.KernelVersionUnsupported(kernelRelease, fixedFloor)
        }
        if (family == ExploitFamily.DIRTYFRAG && isDirtyfragPatchBlocked(securityPatch)) {
            return SupportStatus.SecurityPatchUnsupported(securityPatch.orEmpty())
        }
    }
    return when {
        importedUnusable -> SupportStatus.SelectionUnusable
        !hasProfile -> {
            if (shark != null) {
                if (shizukuStatus != ShizukuStatus.READY) {
                    SupportStatus.AccessPending(shizukuStatus, shizukuInstalled)
                } else {
                    SupportStatus.SharkReady(shark.kind.label, shark.libName)
                }
            } else if (dfKmi != null) {
                SupportStatus.DirtyFragReady(dfKmi.label)
            } else {
                SupportStatus.Missing
            }
        }
        (shizukuEnabled || selectedRoute == Timer98260.BLOCK_KEY) && shizukuStatus != ShizukuStatus.READY ->
            SupportStatus.AccessPending(shizukuStatus, shizukuInstalled)
        else -> SupportStatus.Ready
    }
}
