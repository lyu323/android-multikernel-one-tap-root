package com.sesame.app.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text
import com.sesame.app.data.RootChainPlanner

/** 收录的上游提权项目（仓库、漏洞链、中文说明）。 */
private data class ToolProject(
    val name: String,
    val repo: String,
    val chain: String,
    val note: String,
)

private val PROJECTS = listOf(
    ToolProject("DirtyFragX", "dugongzi/DirtyFragX", "CVE-2026-43284", "页缓存链，中文界面，内置 8 档 KMI 内核模块"),
    ToolProject("DirtyFrag", "mitschud/DirtyFrag", "CVE-2026-43284", "上游原版，三星向，GPL-2.0-only"),
    ToolProject("DFRoot", "diabl0w/DFRoot", "CVE-2026-43284", "原始利用链与 PoC"),
    ToolProject("Root My Android", "NettixDev-ctrl/RootMyAndroid", "三链合一", "本应用主体：GhostLock + Shark-en + DirtyFrag LKM"),
    ToolProject("Sesame / GhostLock", "Haoyu-UT/sesame-root", "CVE-2026-43499", "77 份精确内核配置，现场 profile 生成器"),
    ToolProject("Shark-en", "Yunnijian/Shark-Releases", "98260 / 99491", "42 个预编译 runner，覆盖 6.1–6.18"),
    ToolProject("LSPrivilege", "LSPosed/LSPrivilege", "43499 / 98260", "84 个内核构建 profile，可现场生成"),
    ToolProject("Oplus-Multi-Root", "touchscale/Oplus-Multi-Root", "98260 / 99491", "OPPO / 一加 / 真我多机型，按完整 uname -r 匹配"),
    ToolProject("WysseTemp", "chipupelasmolokom9-ops/honor-temp-root", "CVE-2026-98260", "荣耀 Pad 10 / 5.15.194 实测"),
    ToolProject("arrows-root-m08", "ryuya0124/arrows-root-m08", "定时器链", "FCNT arrows Alpha M08 / 6.1.157"),
    ToolProject("月虹提权助手", "qq2070006042-create/yuehong-privilege-assistant", "多方法启动器", "57 个机型专用载荷 + 8 个 KMI 模块"),
    ToolProject("uhidroot", "aapplle/uhidroot", "CVE-2026-99491", "Wacom HID UAF，24 个 profile"),
    ToolProject("TimerRoot", "MVN123123123123123/TimerRoot", "CVE-2026-98260", "ADB 无线调试 / Shizuku 双入口"),
    ToolProject("DirtyInit", "combeng6th/DirtyInit", "无特权 XFRM", "IpSecManager 原生实现参考"),
    ToolProject("V2301A 专属链", "mcxiaochenn/iqooNeo8-V2301A-DirtyFrag", "CVE-2026-43284", "5.10.246-gki 的 iQOO Neo8 实测"),
    ToolProject("4.14 厂商内核", "MengWanYu/4.14-GhostLock-Root", "内核内存原语", "vivo Y7s / 4.14.186 真 root"),
    ToolProject("Arch-Magic", "gauchitodev/Arch-Magic", "临时 root 起步", "红魔 10 Pro 锁 BL 路径"),
    ToolProject("PicoBox", "Dounx/pico-box", "99491", "PICO Space Pro 头显"),
    ToolProject("awesome-temporary-root", "fynks/awesome-temporary-root", "总索引", "按品牌分页的适配与实测证据表"),
    ToolProject("diting-temp-root", "KrisTHL181/diting-temp-root", "符号表", "5.10.246-diting 内核符号"),
    ToolProject("JANUS-K90", "mingzun09/k90-cve-2026-99491", "CVE-2026-99491", "REDMI K90 系"),
    ToolProject("RootMyS24", "NanoTurtle1145/root-my-s24", "CVE-2026-98260", "三星 S24 系，Knox 不熔断"),
    ToolProject("DirtyFalg-vr", "DONGDERS/DirtyFalg-vr", "vivo 加固分支", "8 个 LKM 覆盖 5.10–6.18"),
    ToolProject("RootMyVivo", "Yukaneko520/RootMyZ9Turbo", "98260", "vivo / iQOO 重启自动恢复"),
    ToolProject("LSPromise", "lsposed/lspromise", "CVE-2026-49881", "Android 17 链，Pixel 10 验证"),
    ToolProject("GhostKey", "Again1996-bit/CVE-2026-98260-GhostKey", "CVE-2026-98260", "带 FailureDiagnoser 专项诊断"),
    ToolProject("KSuRoot", "nmsglmg/temproot-tools-backup", "43499", "机型专用载荷社区备份包"),
    ToolProject("XRING-KSU", "玄戒 O1 系列", "CVE-2026-99491", "小米平板 7S Pro / 15S Pro"),
    ToolProject("GTPro-TempRoot", "uhid 链", "CVE-2026-99491", "荣耀 GT Pro / /dev/uhid"),
    ToolProject("Oplus 多机型", "touchscale/Oplus-Multi-Root", "99491", "Find N5 / Ace 6 / 6.6.118 专用"),
)

private val ASSET_GROUPS = listOf(
    "toolkit/kernel_profiles" to "内核配置（.conf）",
    "toolkit/kernel_modules" to "KMI 内核模块（.ko）",
    "toolkit/symbol_tables" to "内核符号表（.txt）",
    "toolkit/uhid_profiles" to "UHID / 定时器配置（.json）",
    "toolkit/native_sources" to "上游源码资料",
)

@Composable
internal fun ToolsTabScreen() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf<String?>(null) }

    val groups = remember {
        ASSET_GROUPS.associate { (dir, label) ->
            dir to Pair(
                label,
                runCatching { context.assets.list(dir)?.sorted() ?: emptyList() }.getOrDefault(emptyList()),
            )
        }
    }
    val total = groups.values.sumOf { it.second.size }
    val clipboard = remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("工具库", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.TextWhite)
        Text(
            "把 29 个上游提权项目的内核配置、KMI 模块与符号表全部内置进本 APK，离线可查。",
            fontSize = 13.sp, color = ObsidianColors.TextMuted,
        )

        Card {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("内置资产", "$total 项")
                StatItem("收录项目", "${PROJECTS.size} 个")
                StatItem("内核分支", "5.4 – 6.18")
            }
            Spacer(Modifier.height(10.dp))
            ASSET_GROUPS.forEach { (dir, label) ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(label, fontSize = 13.sp, color = ObsidianColors.TextMuted)
                    Text("${groups[dir]?.second?.size ?: 0}", fontSize = 13.sp, color = ObsidianColors.AccentBlue, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 本机路线诊断（依据 uname -r 与上游已知 issue）
        val release = remember { System.getProperty("os.version").orEmpty() }
        val verdict = remember { RootChainPlanner.analyze(release, android.os.Build.MANUFACTURER.orEmpty()) }
        Card {
            Text("本机路线诊断", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
            Spacer(Modifier.height(5.dp))
            Text("内核：$release", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = ObsidianColors.AccentBlue)
            Spacer(Modifier.height(6.dp))
            verdict.reasons.forEach { Text("· $it", fontSize = 12.sp, color = ObsidianColors.TextMuted) }
            Spacer(Modifier.height(6.dp))
            Text("建议顺序", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.AccentGreen)
            verdict.orderedChains.forEachIndexed { i, c -> Text("${i + 1}. $c", fontSize = 12.sp, color = ObsidianColors.TextSecondary) }
            if (verdict.dirtyfragLikelyFutile) {
                Spacer(Modifier.height(6.dp))
                Text("主按钮已改为「生成配置并提权」：不再默认重跑已证实失败的 DirtyFrag LKM；重启不会改变 KMI 模块不匹配这个事实。", fontSize = 12.sp, color = ObsidianColors.AccentAmber)
            }
        }

        Card {
            Text("已知问题（上游 issue）", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
            Spacer(Modifier.height(6.dp))
            listOf(
                "DirtyFrag#227" to "vivo iQOO Neo6 5.10.233-gki：hook fired but module never loads，厂商自编译内核 KMI 模块不匹配",
                "Neo8 专属链#5" to "5.10.218 / Android 14：链路卡在 insmod，64 位 vendor_modprobe 缺 module_load",
                "DFRoot#231" to "detect_ko_target 应取最大候选；libbinderdebug.so 太小会让 CBC 补丁跨过 EOF",
                "DirtyFrag#198" to "MTK 5.10.226：libc++: loading custom module 后内核 panic，LKM 载入阶段崩溃",
                "DFRoot#99" to "5.10.209：触发 hook 后 init/netd SIGSEGV，与注入载荷的可执行映射相关",
            ).forEach { (tag, note) ->
                Text("$tag · $note", fontSize = 11.5.sp, color = ObsidianColors.TextMuted, modifier = Modifier.padding(vertical = 2.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text("若日志停在「libc++: loading custom module」且没有「kernel module: launching bootstrap」，说明 hook 成功但 insmod 失败：重启后改走 Timer / GhostLock，不要反复重跑同一条链。", fontSize = 12.sp, color = ObsidianColors.AccentAmber)
        }

        // 搜索框（不依赖 material3）
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianColors.Card)
                .border(1.dp, ObsidianColors.Border, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Text("搜索项目 / 仓库 / 漏洞链 / 资产文件", fontSize = 11.sp, color = ObsidianColors.TextMuted)
            Spacer(Modifier.height(6.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(color = ObsidianColors.TextWhite, fontSize = 14.sp),
                cursorBrush = SolidColor(ObsidianColors.AccentBlue),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Text("内置资产", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
        ASSET_GROUPS.forEach { (dir, label) ->
            val files = groups[dir]?.second ?: emptyList()
            val matched = if (query.isBlank()) files else files.filter { it.contains(query, true) }
            val list = if (expanded == dir) matched.take(80) else matched.take(6)
            Card {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("$label  ·  ${files.size} 项", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
                    Text(
                        if (expanded == dir) "收起" else "展开",
                        fontSize = 12.sp,
                        color = ObsidianColors.AccentBlue,
                        modifier = Modifier.clickable { expanded = if (expanded == dir) null else dir },
                    )
                }
                list.forEach { f ->
                    Text(
                        "· ${f.take(96)}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ObsidianColors.TextMuted,
                        modifier = Modifier.padding(vertical = 1.dp),
                    )
                }
                if (list.isEmpty()) Text("无匹配项", fontSize = 12.sp, color = ObsidianColors.TextMuted)
                if (matched.size > list.size) Text("… 还有 ${matched.size - list.size} 项", fontSize = 11.sp, color = ObsidianColors.AccentBlue)
            }
        }

        Text("收录的提权项目", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
        val projects = PROJECTS.filter {
            query.isBlank() || listOf(it.name, it.repo, it.chain, it.note).any { s -> s.contains(query, true) }
        }
        projects.forEach { p ->
            Card {
                Text(p.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ObsidianColors.TextWhite)
                Spacer(Modifier.height(3.dp))
                Text(p.repo, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = ObsidianColors.AccentBlue)
                Spacer(Modifier.height(4.dp))
                Text(p.note, fontSize = 12.sp, color = ObsidianColors.TextMuted)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(p.chain, fontSize = 11.sp, color = ObsidianColors.AccentGreen)
                    Text(
                        "复制仓库",
                        fontSize = 12.sp,
                        color = ObsidianColors.AccentBlue,
                        modifier = Modifier.clickable {
                            clipboard.setPrimaryClip(ClipData.newPlainText("repo", p.repo))
                            Toast.makeText(context, "已复制：" + p.repo, Toast.LENGTH_SHORT).show()
                        },
                    )
                }
            }
        }
        if (projects.isEmpty()) Text("无匹配项目", fontSize = 12.sp, color = ObsidianColors.TextMuted)
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Card(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianColors.Card)
            .border(1.dp, ObsidianColors.Border, RoundedCornerShape(14.dp))
            .padding(14.dp),
        content = content,
    )
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.AccentBlue)
        Text(label, fontSize = 11.sp, color = ObsidianColors.TextMuted)
    }
}
