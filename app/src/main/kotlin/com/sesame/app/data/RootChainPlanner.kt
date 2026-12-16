package com.sesame.app.data

/**
 * 依据 `uname -r`、厂商与上游已知 issue，判定本机最可能成功的提权路线。
 *
 * 证据来源（2026-12）：
 * - mitschud/DirtyFrag#227：vivo iQOO Neo6 `5.10.233-gki-g...`，
 *   "hook fired but module never loads"，grep /proc/modules 无 dfroot/ksu。
 *   结论：release 只有 `-gki` 而没有 `androidNN-`，是 vivo 自编译 vendor 内核，
 *   不是标准 GKI 镜像，KMI 模块（vermagic / MODVERSIONS）不匹配。
 * - mcxiaochenn/iqooNeo8-V2301A-DirtyFrag#5：5.10.218 / Android 14 卡在 insmod。
 * - diabl0w/DFRoot#231：detect_ko_target 取第一个存在文件，若其 i_size 小于
 *   dfroot.ko 会在 CBC patch 跨过 EOF 时失败；应取最大的候选。
 * - RootMyAndroid README_ZH：InfinityCore Timer（98260）明确适用
 *   "GhostLock 路线被修补的新内核（例如 Redmi K50 Ultra 5.10.246）"。
 */
internal object RootChainPlanner {

    enum class Action { RUN, GENERATE, SHIZUKU }

    data class Verdict(
        /** release 里只有 `-gki` 而没有 androidNN- 前缀：厂商自编译 vendor 内核。 */
        val vendorGkiOnly: Boolean,
        val branch: String,
        val ghostlockFixedFloor: String?,
        val reasons: List<String>,
        /** 中文路线名，按建议顺序。 */
        val orderedChains: List<String>,
        /** 预编译 KMI 模块在本机已证实加载不了，主按钮不应再默认跑它。 */
        val dirtyfragLikelyFutile: Boolean = false,
        /** 主按钮应该做什么，而不是盲目 RUN。 */
        val recommendedAction: Action = Action.RUN,
    )

    /** 上游修复线，与 SupportStatus.fixedKernelFloorFor 的 GHOSTLOCK 表一致。 */
    private val ghostlockFloor = mapOf(
        "5.10" to 261, "5.15" to 212, "6.1" to 175,
        "6.6" to 140, "6.12" to 86, "6.18" to 27,
    )

    fun analyze(release: String, manufacturer: String): Verdict {
        val branch = Regex("^(\\d+\\.\\d+)").find(release.trim())?.groupValues?.get(1) ?: "?"
        val patch = Regex("^\\d+\\.\\d+\\.(\\d+)").find(release.trim())
            ?.groupValues?.get(1)?.toIntOrNull()
        val floor = ghostlockFloor[branch]
        val ghostlockFixed = if (floor != null && patch != null && patch >= floor)
            "$branch.$floor" else null

        val hasStandardKmi = Regex("android\\d+").containsMatchIn(release)
        val isVivo = manufacturer.equals("vivo", true) ||
            manufacturer.equals("iqoo", true)
        // 标准 GKI release 形如 5.10.246-android12-9-...；厂商自编译形如
        // 5.10.246-gki-g8c3d0d7851ff（只有 -gki 与 commit hash）。
        val vendorGkiOnly = !hasStandardKmi &&
            (release.contains("-gki") || isVivo)

        val reasons = mutableListOf<String>()
        val chains = mutableListOf<String>()

        if (vendorGkiOnly) {
            reasons += "内核串「$release」只有 -gki 后缀、没有 androidNN- 标记，属于厂商自编译 vendor 内核"
            reasons += "这类内核的 vermagic / MODVERSIONS 与预编译 KMI 模块不匹配，insmod 会静默失败"
            reasons += "对应上游已知问题：DirtyFrag#227（iQOO Neo6 5.10.233）、Neo8 专属链#5（5.10.218）"
            // 不依赖 KMI 模块的路线优先。
            if (ghostlockFixed == null) {
                chains += "GhostLock（CVE-2026-43499，分支修复线 $branch.${floor ?: "?"}，本机未到）"
                reasons += "本机 $release 低于 GhostLock 修复线 $branch.$floor，理论可用，需现场生成 profile"
            }
            chains += "InfinityCore Timer（CVE-2026-98260，5.10.246 有实测）"
            chains += "Shark-en（98260 / 99491）"
            chains += "DirtyFrag LKM（本机 KMI 模块可能加载不了，降为最后备选）"
        } else {
            reasons += "内核串含标准 KMI 标记，预编译 dfroot.ko 的 vermagic 匹配概率较高"
            chains += "DirtyFrag LKM（CVE-2026-43284）"
            if (ghostlockFixed == null) chains += "GhostLock（CVE-2026-43499）"
            chains += "InfinityCore Timer（CVE-2026-98260）"
            chains += "Shark-en（98260 / 99491）"
        }
        val futile = vendorGkiOnly
        val action = when {
            futile -> Action.GENERATE
            else -> Action.RUN
        }
        return Verdict(
            vendorGkiOnly, branch, ghostlockFixed, reasons, chains,
            dirtyfragLikelyFutile = futile,
            recommendedAction = action,
        )
    }

    /**
     * dfroot.ko 需要写进某个 vendor_file 的页缓存；候选必须 >= ko 大小。
     * 注意：untrusted_app 域对这些 vendor_file 通常 stat 不到（返回 0），
     * 大小以 native 侧 crash_dump 桥读到的为准，App 只列路径不据此下结论。
     */
    val koTargetCandidates = listOf(
        "/vendor/lib64/libbinderdebug.so",
        "/vendor/lib64/libstagefrighthw.so",
        "/vendor/lib64/libstagefright_aidl_bufferpool2.so",
        "/vendor/lib64/android.hardware.audio.common@4.0-util.so",
    )
}
