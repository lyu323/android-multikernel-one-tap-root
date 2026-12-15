package com.sesame.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.BuildConfig
import com.sesame.app.R
import top.yukonga.miuix.kmp.basic.Text

@Composable
internal fun AboutScreen(onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.about),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = ObsidianSpace.ScreenH)
                .staggeredEntrance(delayMillis = 0),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(ObsidianColors.Card)
                    .border(1.dp, ObsidianColors.BorderStrong, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.TextWhite,
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianColors.PillBg)
                    .border(1.dp, ObsidianColors.Border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                    fontSize = 12.sp,
                    color = ObsidianColors.TextSecondary,
                )
            }

            Spacer(Modifier.height(26.dp))
            SectionLabel(stringResource(R.string.about_origins))
            ObsidianCard(cornerRadius = 20.dp) {
                ObsidianArrowRow(
                    icon = Icons.Rounded.Memory,
                    title = "GhostLock",
                    summary = "Профили ядер и таймер · Haoyu-UT/sesame-root",
                    onClick = { uriHandler.openUri("https://github.com/Haoyu-UT/sesame-root") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Bolt,
                    title = "DirtyFrag",
                    summary = "LKM CVE-2026-43284 · mitschud/DirtyFrag",
                    onClick = { uriHandler.openUri("https://github.com/mitschud/DirtyFrag") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Shield,
                    title = "DirtyFrag VR Disarm",
                    summary = "Разоружение vivo vr.ko · DONGDERS/DirtyFalg-vr",
                    onClick = { uriHandler.openUri("https://github.com/DONGDERS/DirtyFalg-vr") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Terminal,
                    title = "Shark-en",
                    summary = "Раннеры 6.1–6.18 · kpgc10kai/Shark-en",
                    onClick = { uriHandler.openUri("https://github.com/kpgc10kai/Shark-en") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Timer,
                    title = "TimerRoot",
                    summary = "Профили CVE-2026-98260 · MVN123123123123123/TimerRoot",
                    onClick = { uriHandler.openUri("https://github.com/MVN123123123123123/TimerRoot") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Hub,
                    title = "ExtractKit",
                    summary = "Профили Honor/MagicOS (CVE-2026-98260) · qq2770355800/ExtractKit",
                    onClick = { uriHandler.openUri("https://github.com/qq2770355800/ExtractKit") },
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionLabel(stringResource(R.string.about_open_source))
            ObsidianCard(cornerRadius = 20.dp) {
                ObsidianArrowRow(
                    icon = Icons.Rounded.Code,
                    title = "Root My Android",
                    summary = "github.com/NettixDev-ctrl/RootMyAndroid",
                    onClick = { uriHandler.openUri("https://github.com/NettixDev-ctrl/RootMyAndroid") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Hub,
                    title = "Shizuku API",
                    summary = "github.com/RikkaApps/Shizuku",
                    onClick = { uriHandler.openUri("https://github.com/RikkaApps/Shizuku") },
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Description,
                    title = "Apache License 2.0",
                    summary = "Open-source runtime & components",
                    onClick = { uriHandler.openUri("https://www.apache.org/licenses/LICENSE-2.0") },
                )
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.opensource_info),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = ObsidianColors.TextMuted,
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = ObsidianColors.TextSecondary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp, start = 2.dp),
    )
}
