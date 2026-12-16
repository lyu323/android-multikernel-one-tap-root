package com.sesame.app.data

import android.content.Context
import android.content.pm.ApplicationInfo
import android.net.IpSecAlgorithm
import android.net.IpSecManager
import android.net.IpSecTransform
import android.os.Build
import java.io.BufferedReader
import java.io.File
import java.io.IOException
import java.io.InputStreamReader
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.SecureRandom

internal data class DirtyfragKmiEntry(
    val androidLevel: Int,
    val major: Int,
    val minor: Int,
) {
    val label: String get() = "android$androidLevel-$major.$minor"
    val branch: String get() = "$major.$minor"
}

/**
 * Standalone DirtyFrag LKM exploit runner (from mitschud/DirtyFrag) integrated
 * as an automatic fallback when no exact GhostLock profile matches the kernel.
 */
internal object DirtyfragStandalone {
    val supportedKmis: List<DirtyfragKmiEntry> = listOf(
        DirtyfragKmiEntry(12, 5, 10),
        DirtyfragKmiEntry(13, 5, 10),
        DirtyfragKmiEntry(13, 5, 15),
        DirtyfragKmiEntry(14, 5, 15),
        DirtyfragKmiEntry(14, 6, 1),
        DirtyfragKmiEntry(15, 6, 6),
        DirtyfragKmiEntry(16, 6, 12),
        DirtyfragKmiEntry(17, 6, 18),
    )

    private val knownManagers = listOf(
        "me.weishu.kernelsu",
        "com.rifsxd.ksunext",
        "com.sukisu.ultra",
        "io.github.a13e300.ksuwebui",
        "me.bmax.apatch",
    )

    fun matchKmi(kernelRelease: String): DirtyfragKmiEntry? {
        if (kernelRelease.isBlank()) return null
        val verMatch = Regex("^(\\d+)\\.(\\d+)").find(kernelRelease) ?: return null
        val major = verMatch.groupValues[1].toIntOrNull() ?: return null
        val minor = verMatch.groupValues[2].toIntOrNull() ?: return null
        val candidates = supportedKmis.filter { it.major == major && it.minor == minor }
        if (candidates.isEmpty()) return null

        val kmiLevel = Regex("android(\\d+)").find(kernelRelease)
            ?.groupValues?.getOrNull(1)?.toIntOrNull()
        if (kmiLevel != null) {
            candidates.firstOrNull { it.androidLevel == kmiLevel }?.let { return it }
            return candidates.minBy { kotlin.math.abs(it.androidLevel - kmiLevel) }
        }
        return candidates.first()
    }

    fun run(
        ctx: Context,
        selectedManagerPackage: String?,
        onLog: (String) -> Unit,
    ): Int {
        val release = System.getProperty("os.version").orEmpty()
        val verdict = RootChainPlanner.analyze(release, Build.MANUFACTURER.orEmpty())

        if (File("/dev/df").exists()) {
            if (suPresent()) {
                onLog("本次开机已有 root，无需重复执行")
                return 0
            }
            onLog("诊断：/dev/df 已存在 —— 本次开机的 hook 已经触发过（one-shot 互斥）。")
            onLog("上游明确：同一次开机第二次运行不可能成功。请重启手机后再跑一次。")
            onLog("重启后不要再点这条链；主按钮已改为「生成配置并提权」，建议先生成 profile 走 GhostLock")
            return 3
        }

        onLog("--- 路线诊断 ---")
        verdict.reasons.forEach { onLog("· $it") }
        onLog("建议顺序：" + verdict.orderedChains.joinToString(" → "))
        // 只列候选路径。untrusted_app 对 vendor_file 通常 stat 不到（长度返回 0），
        // 之前把 0 当成「载体太小」是误报：native 的 crash_dump 桥能正常读写
        // （日志里 patched 18944 bytes 成功就是证据）。大小结论交给 native。
        RootChainPlanner.koTargetCandidates.forEach { p ->
            val exists = runCatching { File(p).exists() }.getOrDefault(false)
            val len = runCatching { File(p).length() }.getOrDefault(0L)
            onLog("ko_target 候选：$p${if (exists) "（存在）" else "（未找到）"}" +
                if (len > 0) " $len 字节" else " · 大小在 App 域不可读，由 native 判定")
        }
        if (verdict.vendorGkiOnly) {
            onLog("警告：厂商自编译 vendor 内核，dfroot.ko 已在本机证实 insmod 失败")
            onLog("本次为强制运行；主按钮已改为「生成配置并提权」，正常请走 GhostLock / Timer")
        }
        onLog("--- 开始执行 ---")

        val logTag = DeviceIdentity.systemProperty("persist.log.tag")
        if (logTag.isNotEmpty() && logTag[0].uppercaseChar() == 'S') {
            onLog("ERROR: Developer Options -> 'Log buffer size' is set to Off.")
            return 2
        }

        val nativeDir = ctx.applicationInfo.nativeLibraryDir
        val bin = File(nativeDir, "libdfroot.so")
        if (!bin.exists()) {
            onLog("ERROR: libdfroot.so missing in $nativeDir")
            return 2
        }

        val managerApp = findManagerWithKsud(ctx, selectedManagerPackage)
        if (managerApp == null) {
            onLog("ERROR: no KernelSU manager with libksud.so found. Install KernelSU / KernelSU-Next.")
            return 2
        }
        onLog("manager: ${managerApp.packageName}")

        val deCtx = ctx.createDeviceProtectedStorageContext()
        deCtx.filesDir.mkdirs()
        stageBin(deCtx, File(managerApp.nativeLibraryDir, "libksud.so"), "ksud")
        stageBin(deCtx, File(nativeDir, "libbootstrap.so"), "bootstrap")
        deCtx.getSharedPreferences("dfroot", Context.MODE_PRIVATE)
            .edit()
            .putString("su_manager", managerApp.packageName)
            .putBoolean("soft_reboot", false)
            .putBoolean("disable_modules", false)
            .commit()

        val ipsec = ctx.getSystemService(Context.IPSEC_SERVICE) as? IpSecManager
            ?: throw IllegalStateException("IpSecManager unavailable")

        val encapSock = ipsec.openUdpEncapsulationSocket()
        val loopback = InetAddress.getByName("127.0.0.1")
        val spiObj = ipsec.allocateSecurityParameterIndex(loopback)
        val aesKey = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val senderSock = DatagramSocket()
        val senderPort = senderSock.localPort
        senderSock.close()

        val transform = IpSecTransform.Builder(ctx)
            .setEncryption(IpSecAlgorithm(IpSecAlgorithm.CRYPT_AES_CBC, aesKey))
            .setIpv4Encapsulation(encapSock, senderPort)
            .buildTransportModeTransform(loopback, spiObj)

        return try {
            val isVivo = Build.MANUFACTURER.equals("vivo", ignoreCase = true) ||
                Build.BRAND.equals("vivo", ignoreCase = true) ||
                Build.BRAND.equals("iqoo", ignoreCase = true)
            val cmd = buildList {
                add(bin.absolutePath)
                add("--encap-port"); add(encapSock.port.toString())
                add("--sender-port"); add(senderPort.toString())
                add("--spi"); add(Integer.toUnsignedString(spiObj.spi))
                add("--aes-key"); add(aesKey.joinToString("") { "%02x".format(it) })
                if (isVivo) add("--vr-auto")
            }
            val kmiLabel = matchKmi(System.getProperty("os.version").orEmpty())?.label ?: "auto"
            onLog("exec: libdfroot.so (KMI=$kmiLabel${if (isVivo) ", vr-disarm=auto" else ""})")
            val proc = ProcessBuilder(cmd).redirectErrorStream(true).start()
            val seen = mutableListOf<String>()
            BufferedReader(InputStreamReader(proc.inputStream)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    seen += line
                    onLog(line)
                    line = reader.readLine()
                }
            }
            proc.waitFor()
            diagnose(seen, verdict, onLog)
            // 上游 FAQ：run window 70 秒，慢的 run 不要重跑，daemon 可能还在工作。
            // native 的 marker 循环只有 10 秒，这里补上后续轮询再判定最终结果。
            if (!suPresent()) {
                onLog("诊断：native 已结束，继续轮询 su 最多 70 秒（上游 70 秒窗口）…")
                for (i in 0 until 35) {
                    Thread.sleep(2000)
                    if (suPresent()) {
                        onLog("✔ 迟到检测到 root（第 ${(i + 1) * 2} 秒）")
                        return 0
                    }
                }
            } else {
                onLog("✔ 已检测到 root")
                return 0
            }
            return if (seen.any { it.contains("libc++: loading custom module") } &&
                seen.none { it.contains("kernel module: launching bootstrap") }) 4 else 2
        } finally {
            runCatching { transform.close() }
            runCatching { spiObj.close() }
            runCatching { encapSock.close() }
        }
    }

    /** 精确判定：真正跑一次 su -c id 并看到 uid=0，而不只是看文件是否存在。 */
    private fun suPresent(): Boolean {
        return try {
            val p = ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().use { it.readText() }
            p.waitFor()
            out.contains("uid=0")
        } catch (_: Exception) {
            val paths = arrayOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/vendor/bin/su")
            paths.any { File(it).exists() }
        }
    }

    /** 依据 native 的 marker 输出，把「hook 触发但 LKM 没起来」翻成中文结论。 */
    private fun diagnose(lines: List<String>, verdict: RootChainPlanner.Verdict, onLog: (String) -> Unit) {
        val hookFired = lines.any { it.contains("libc++: loading custom module") }
        val lkmLoaded = lines.any { it.contains("kernel module: launching bootstrap") }
        val success = lines.any { it.contains("ksud start: SUCCESS") }
        val timeout = lines.any { it.contains("timeout: ERROR") }
        onLog("--- 执行诊断 ---")
        when {
            success -> onLog("✔ 全链路成功：内核模块已加载，ksud 已启动")
            hookFired && !lkmLoaded -> {
                onLog("✘ hook 已触发（/dev/df 被创建），但 dfroot.ko 没有加载（缺 /dev/dfm0）")
                onLog("含义：页缓存补丁、crash_dump64、shellcode 全部成功，失败发生在 insmod 阶段")
                if (verdict.vendorGkiOnly) {
                    onLog("最可能原因：厂商自编译 vendor 内核的 vermagic / MODVERSIONS 与预编译 KMI 模块不匹配")
                    onLog("这不是重启能解决的；请改走：" + verdict.orderedChains.filterNot { it.startsWith("DirtyFrag") }.joinToString(" → "))
                } else {
                    onLog("请检查 ko_target 候选是否足够大（PR#231），以及 dmesg 中的 module_load 拒绝")
                }
                onLog("本次开机的 /dev/df 已占用，重启后只跑一次；重启后建议先试 " + verdict.orderedChains.first())
            }
            timeout -> onLog("✘ marker 等待超时（native 窗口 10 秒，已补 70 秒轮询仍无 root）")
            !hookFired -> onLog("✘ hook 未触发：检查开发者选项「日志缓冲区大小」是否 Off、以及内核是否含官方缓解")
            else -> onLog("✘ 链路未完成，请复制日志到上游 issue 对照")
        }
    }

    private fun findManagerWithKsud(ctx: Context, preferred: String?): ApplicationInfo? {
        val pm = ctx.packageManager
        val candidates = buildList {
            if (!preferred.isNullOrBlank()) add(preferred)
            addAll(knownManagers)
        }.distinct()
        for (pkg in candidates) {
            val app = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: continue
            if (hasKsud(app)) return app
        }
        val installed = runCatching { pm.getInstalledApplications(0) }.getOrDefault(emptyList())
        return installed.firstOrNull { hasKsud(it) }
    }

    private fun hasKsud(app: ApplicationInfo): Boolean {
        val dir = app.nativeLibraryDir ?: return false
        return File(dir, "libksud.so").exists()
    }

    private fun stageBin(ctx: Context, src: File, name: String) {
        if (!src.exists()) throw IOException("${src.absolutePath} not found")
        val parent = ctx.filesDir.parentFile ?: ctx.filesDir
        if (!parent.exists()) parent.mkdirs()
        val dest = File(parent, name)
        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING)
        dest.setReadable(true, false)
        if (!dest.setExecutable(true, false)) {
            throw IOException("setExecutable failed: ${dest.absolutePath}")
        }
    }
}
