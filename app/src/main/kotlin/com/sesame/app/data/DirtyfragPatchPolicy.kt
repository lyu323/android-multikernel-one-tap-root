package com.sesame.app.data

/**
 * 安全补丁日期在这里只用于提示，不再作为硬阻断。
 *
 * 原因：厂商补丁日期与内核是否真的合入 CVE-2026-43284 缓解并不一一对应，
 * 同一日期的不同机型（例如 5.10.246-gki 的 vivo / iQOO）表现不同；上游
 * DirtyFragX 的 FAQ 也明确「内核太新 / 厂商 backport / 6.1 意外缓解」才是
 * patching failed 的三种真实原因。权威判据是 SupportStatus.kt 的
 * fixedKernelFloorFor()：按 uname -r 的分支逐条比对上游修复线。
 *
 * 因此这里返回 false，让按钮可用；失败时由利用链自身的输出告诉用户原因。
 */
internal fun isDirtyfragPatchBlocked(patch: String?): Boolean = false
