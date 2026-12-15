package com.sesame.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AltRoute
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.domain.model.ShizukuStatus
import com.sesame.app.ui.state.AdvancedActions
import com.sesame.app.ui.state.HomeActions
import com.sesame.app.ui.state.ReportActions
import com.sesame.app.ui.state.RunSettingsActions
import com.sesame.app.ui.state.SessionState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text

@Composable
internal fun LogsTabScreen(
    state: SessionState,
    homeActions: HomeActions,
    reportActions: ReportActions,
    modifier: Modifier = Modifier,
) {
    val lines = state.run.logLines
    val listState = rememberLazyListState()
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.scrollToItem(lines.lastIndex)
    }

    val statusDot = when (state.run.status) {
        RunStatus.Running -> ObsidianColors.AccentBlue
        RunStatus.Success -> ObsidianColors.AccentGreen
        RunStatus.Failure -> ObsidianColors.AccentCoral
        RunStatus.Idle -> ObsidianColors.TextMuted
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg)
            .padding(horizontal = ObsidianSpace.ScreenH),
    ) {
        Spacer(Modifier.height(ObsidianSpace.ScreenTop))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(delayMillis = 0),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .height(35.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ObsidianColors.PillBg)
                        .border(1.dp, ObsidianColors.Border, RoundedCornerShape(999.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusDot),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = lastRunSummary(state),
                        fontSize = 12.8.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .height(35.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(ObsidianColors.Card)
                    .border(1.dp, ObsidianColors.Border, RoundedCornerShape(11.dp))
                    .bounceClick(pressedScale = 0.94f, onClick = homeActions::openLastRunLog)
                    .padding(horizontal = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = ObsidianColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.logs_open_saved),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = ObsidianColors.TextPrimary,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(ObsidianColors.Card)
                    .border(1.dp, ObsidianColors.Border, RoundedCornerShape(11.dp))
                    .bounceClick(pressedScale = 0.90f, onClick = reportActions::onCopyLogs),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.action_copy),
                    tint = ObsidianColors.TextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .staggeredEntrance(delayMillis = 45)
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianColors.Card)
                .border(1.dp, ObsidianColors.Border, RoundedCornerShape(18.dp))
                .padding(14.dp),
        ) {
            if (lines.isEmpty()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(ObsidianColors.IconBoxBg)
                            .border(1.dp, ObsidianColors.IconBoxBorder, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = ObsidianColors.TextSecondary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.logs_empty_title),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextWhite,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = stringResource(R.string.logs_empty_summary),
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = ObsidianColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                SelectionContainer {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(lines) { line ->
                            Text(
                                text = line.text
                                    .removePrefix("<-> ")
                                    .removePrefix("<b> ")
                                    .removePrefix("<s> ")
                                    .removePrefix("<k> ")
                                    .trimEnd('\r', '\n'),
                                color = logLineToneColor(line.color),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                            )
                        }
                    }
                }
            }
        }

        PrimaryPillButton(
            text = stringResource(R.string.run_log_export),
            icon = Icons.Rounded.IosShare,
            enabled = true,
            onClick = homeActions::exportReport,
            modifier = Modifier
                .staggeredEntrance(delayMillis = 85)
                .padding(vertical = 12.dp),
        )
    }
}

@Composable
internal fun SettingsTabScreen(
    state: SessionState,
    homeActions: HomeActions,
    runSettingsActions: RunSettingsActions,
    advancedActions: AdvancedActions,
    kernelCatalogSummary: String = "",
    onOpenSupportedKernels: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ObsidianSpace.ScreenH),
    ) {
        Spacer(Modifier.height(ObsidianSpace.ScreenTop))
        Column(modifier = Modifier.staggeredEntrance(delayMillis = 0)) {
            SectionHeader(stringResource(R.string.settings_group_profile))
            ObsidianCard(cornerRadius = ObsidianSpace.CardRadius) {
                ObsidianArrowRow(
                    icon = Icons.Rounded.Tune,
                    title = stringResource(R.string.home_generate_profile),
                    summary = stringResource(R.string.home_generate_profile_summary),
                    onClick = homeActions::openGeneration,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.FolderOpen,
                    title = stringResource(R.string.load_config_title),
                    summary = stringResource(R.string.home_load_summary),
                    onClick = homeActions::selectProfileFile,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Layers,
                    title = stringResource(R.string.parameters),
                    summary = stringResource(R.string.parameters_summary),
                    onClick = advancedActions::openParameters,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.Memory,
                    title = stringResource(R.string.supported_kernels_title),
                    summary = kernelCatalogSummary.ifBlank { null },
                    onClick = onOpenSupportedKernels,
                )
                val showRoute = state.support.hasProfile ||
                    state.support.routeCandidates.isNotEmpty() ||
                    state.support.carrierCandidates.size > 1 ||
                    state.support.dirtyFragSelectable
                if (showRoute) {
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.AutoMirrored.Rounded.AltRoute,
                        title = stringResource(R.string.route_choice_title),
                        summary = routeMatrixSummary(state),
                        onClick = homeActions::chooseRoute,
                    )
                }
            }
        }

        Spacer(Modifier.height(ObsidianSpace.SectionGap))
        Column(modifier = Modifier.staggeredEntrance(delayMillis = 45)) {
            SectionHeader(stringResource(R.string.settings_group_execution))
            ObsidianCard(cornerRadius = ObsidianSpace.CardRadius) {
                ObsidianSwitchRow(
                    icon = Icons.Rounded.Shield,
                    title = stringResource(R.string.safe_mode_label),
                    summary = stringResource(R.string.safe_mode_summary),
                    checked = state.runSettings.safeModeEnabled,
                    onCheckedChange = runSettingsActions::safeModeChanged,
                )
                ObsidianCardDivider()
                ObsidianSwitchRow(
                    icon = Icons.Rounded.Terminal,
                    title = stringResource(R.string.shizuku_label),
                    summary = stringResource(
                        when {
                            !state.access.shizukuEnabled -> R.string.shizuku_summary
                            state.access.shizukuStatus == ShizukuStatus.READY -> R.string.shizuku_status_ready
                            state.access.shizukuStatus == ShizukuStatus.PERMISSION_REQUIRED -> R.string.shizuku_status_permission_required
                            state.access.shizukuStatus == ShizukuStatus.NOT_RUNNING -> R.string.shizuku_status_not_running
                            else -> R.string.shizuku_status_checking
                        },
                    ),
                    checked = state.access.shizukuEnabled,
                    onCheckedChange = runSettingsActions::shizukuChanged,
                )
                ObsidianCardDivider()
                val tagMode = stringResource(vrKoModeLabelRes(state.runSettings.vrKoTagClear))
                val selinuxMode = stringResource(vrKoModeLabelRes(state.runSettings.vrKoSelinuxBlock))
                ObsidianArrowRow(
                    icon = Icons.Rounded.Security,
                    title = stringResource(R.string.vr_ko_entry_label),
                    summary = stringResource(R.string.vr_ko_entry_summary, tagMode, selinuxMode),
                    onClick = runSettingsActions::openVrKo,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = stringResource(R.string.manager_label),
                    summary = state.access.selectedManagerPackage ?: stringResource(R.string.manager_summary_auto),
                    onClick = advancedActions::openManagerPicker,
                )
            }
        }

        Spacer(Modifier.height(ObsidianSpace.SectionGap))
        Column(modifier = Modifier.staggeredEntrance(delayMillis = 90)) {
            SectionHeader(stringResource(R.string.settings_group_diagnostics))
            ObsidianCard(cornerRadius = ObsidianSpace.CardRadius) {
                ObsidianArrowRow(
                    icon = Icons.Rounded.Analytics,
                    title = stringResource(R.string.measurements_title),
                    summary = stringResource(R.string.measurements_summary),
                    onClick = advancedActions::openMeasurements,
                )
                ObsidianCardDivider()
                ObsidianSwitchRow(
                    icon = Icons.Rounded.BugReport,
                    title = stringResource(R.string.debug_kernel_log),
                    summary = stringResource(R.string.debug_kernel_log_summary),
                    checked = state.runSettings.debugKernelLogEnabled,
                    onCheckedChange = advancedActions::debugKernelLogChanged,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Rounded.IosShare,
                    title = stringResource(R.string.run_log_export),
                    summary = stringResource(R.string.home_export_report_summary),
                    onClick = homeActions::exportReport,
                )
                ObsidianCardDivider()
                ObsidianArrowRow(
                    icon = Icons.Outlined.Info,
                    title = stringResource(R.string.about),
                    summary = stringResource(R.string.about_summary),
                    onClick = advancedActions::showAbout,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = ObsidianColors.TextSecondary,
        modifier = Modifier.padding(bottom = 8.dp, start = 2.dp),
    )
}

internal fun logLineToneColor(color: Int): Color = when (color) {
    0xFFFF6B6B.toInt() -> ObsidianColors.AccentCoral
    0xFF5FD68A.toInt() -> ObsidianColors.AccentGreen
    0xFFFFC94D.toInt() -> ObsidianColors.AccentAmber
    0xFF60A5FA.toInt() -> ObsidianColors.AccentBlue
    else -> Color(0xFFD1D5DB)
}
