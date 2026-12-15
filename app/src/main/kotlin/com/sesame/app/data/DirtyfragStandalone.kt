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
        if (File("/dev/df").exists()) {
            if (suPresent()) {
                onLog("already rooted this boot, nothing to do")
                return 0
            }
            onLog("/dev/df exists but no su appeared: the hook already fired this boot.")
            onLog("Reboot, then run once.")
            return 2
        }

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
            BufferedReader(InputStreamReader(proc.inputStream)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    onLog(line)
                    line = reader.readLine()
                }
            }
            proc.waitFor()
        } finally {
            runCatching { transform.close() }
            runCatching { spiObj.close() }
            runCatching { encapSock.close() }
        }
    }

    private fun suPresent(): Boolean {
        val paths = arrayOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/vendor/bin/su")
        return paths.any { File(it).exists() }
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
