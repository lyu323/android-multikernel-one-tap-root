package com.sesame.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.domain.model.VrKoMode
import com.sesame.app.ui.state.SessionState
import com.sesame.app.ui.state.VrKoActions
import top.yukonga.miuix.kmp.basic.Text

internal fun vrKoModeLabelRes(mode: VrKoMode): Int = when (mode) {
    VrKoMode.AUTO -> R.string.vr_ko_mode_auto
    VrKoMode.ON -> R.string.vr_ko_mode_on
    VrKoMode.OFF -> R.string.vr_ko_mode_off
}

@Composable
private fun vrKoTagClearSummary(release: String, mode: VrKoMode): String {
    val major = release.substringBefore('.').toIntOrNull()
    return when {
        mode == VrKoMode.OFF -> stringResource(R.string.vr_ko_tag_clear_summary_off)
        mode == VrKoMode.ON && (major == null || major < 6) ->
            stringResource(R.string.vr_ko_tag_clear_summary_on_5x)
        mode == VrKoMode.ON -> stringResource(R.string.vr_ko_tag_clear_summary_on)
        major == null -> stringResource(R.string.vr_ko_tag_clear_summary_auto_unknown)
        major < 6 -> stringResource(R.string.vr_ko_tag_clear_summary_auto_5x)
        else -> stringResource(R.string.vr_ko_tag_clear_summary_auto_6x)
    }
}

@Composable
private fun vrKoSelinuxBlockSummary(release: String, mode: VrKoMode): String {
    val is198 = release.startsWith("5.10.198")
    return when {
        mode == VrKoMode.OFF -> stringResource(R.string.vrko_selinux_block_summary_off)
        mode == VrKoMode.ON && !is198 ->
            stringResource(R.string.vrko_selinux_block_summary_on_other)
        mode == VrKoMode.ON -> stringResource(R.string.vrko_selinux_block_summary_on)
        is198 -> stringResource(R.string.vrko_selinux_block_summary_auto_198)
        else -> stringResource(R.string.vrko_selinux_block_summary_auto_other)
    }
}

@Composable
internal fun VrKoScreen(
    state: SessionState,
    actions: VrKoActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.vr_ko_entry_label),
            onBack = actions::close,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            VrKoModeCard(
                title = stringResource(R.string.vr_ko_tag_clear_label),
                summary = vrKoTagClearSummary(state.device.kernelRelease, state.runSettings.vrKoTagClear),
                selected = state.runSettings.vrKoTagClear,
                onSelect = actions::tagClearChanged,
            )
            VrKoModeCard(
                title = stringResource(R.string.vrko_selinux_block_label),
                summary = vrKoSelinuxBlockSummary(state.device.kernelRelease, state.runSettings.vrKoSelinuxBlock),
                selected = state.runSettings.vrKoSelinuxBlock,
                onSelect = actions::selinuxBlockChanged,
            )
            ObsidianCard(
                cornerRadius = 18.dp,
                insideMargin = PaddingValues(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.vr_ko_scope),
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = ObsidianColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun VrKoModeCard(
    title: String,
    summary: String,
    selected: VrKoMode,
    onSelect: (VrKoMode) -> Unit,
) {
    ObsidianCard(
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(18.dp),
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = ObsidianColors.TextWhite,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = summary,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = ObsidianColors.TextSecondary,
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianColors.Bg)
                .border(1.dp, ObsidianColors.Border, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            VrKoMode.entries.forEach { mode ->
                val isSelected = mode == selected
                val segBg by animateColorAsState(
                    targetValue = if (isSelected) ObsidianColors.PrimaryBtnBg else ObsidianColors.Bg,
                    animationSpec = tween(180),
                    label = "vrSegBg",
                )
                val segFg by animateColorAsState(
                    targetValue = if (isSelected) ObsidianColors.PrimaryBtnText else ObsidianColors.TextSecondary,
                    animationSpec = tween(180),
                    label = "vrSegFg",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(segBg)
                        .bounceClick(pressedScale = 0.94f) { onSelect(mode) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(vrKoModeLabelRes(mode)),
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = segFg,
                    )
                }
            }
        }
    }
}
