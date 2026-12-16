package com.sesame.app.ui

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.data.RootChainPlanner
import com.sesame.app.data.profile.RouteCarriers
import com.sesame.app.domain.model.ShizukuStatus
import com.sesame.app.ui.state.HomeActions
import com.sesame.app.ui.state.SessionState
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
internal fun HomeScreen(
    state: SessionState,
    actions: HomeActions,
    kernelBadgeText: String = "",
    onOpenSupportedKernels: () -> Unit = {},
    onOpenLogsTab: () -> Unit = actions::openLastRunLog,
    modifier: Modifier = Modifier,
) {
    val status = supportStatusOf(state)
    val copy = statusCopy(state, status)
    val deviceModel = state.device.deviceName.ifBlank { Build.MODEL.ifBlank { "Android Device" } }
    val manufacturer = Build.MANUFACTURER.trim().lowercase()
    val androidBadge = buildList {
        val ver = Build.VERSION.RELEASE?.trim().orEmpty()
        if (ver.isNotEmpty()) add("Android $ver")
        if (manufacturer.isNotEmpty()) add(manufacturer)
        else if (state.device.socName.isNotBlank()) add(state.device.socName)
    }.joinToString(" · ")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ObsidianSpace.ScreenH),
        ) {
            Spacer(Modifier.height(ObsidianSpace.ScreenTop))
            Column(modifier = Modifier.staggeredEntrance(delayMillis = 0)) {
                Text(
                    text = deviceModel,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianColors.TextWhite,
                )
                if (androidBadge.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .padding(top = 7.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ObsidianColors.PillBg)
                            .border(1.dp, ObsidianColors.Border, RoundedCornerShape(999.dp))
                            .bounceClick(pressedScale = 0.94f) { actions.showDeviceInfo() }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = androidBadge,
                            fontSize = 12.8.sp,
                            fontWeight = FontWeight.Medium,
                            color = ObsidianColors.TextSecondary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(ObsidianSpace.SectionGap))
            Box(modifier = Modifier.staggeredEntrance(delayMillis = 45)) {
                HeroStatusCard(
                    state = state,
                    status = status,
                    copy = copy,
                    onViewLog = onOpenLogsTab,
                )
            }

            val showRouteEntry = state.support.hasProfile ||
                state.support.routeCandidates.isNotEmpty() ||
                state.support.carrierCandidates.size > 1 ||
                state.support.dirtyFragSelectable
            if (showRouteEntry) {
                Spacer(Modifier.height(ObsidianSpace.CardGap))
                ObsidianCard(
                    modifier = Modifier.staggeredEntrance(delayMillis = 75),
                    cornerRadius = ObsidianSpace.CardRadius,
                ) {
                    ObsidianArrowRow(
                        title = stringResource(R.string.route_choice_title),
                        summary = routeMatrixSummary(state),
                        onClick = actions::chooseRoute,
                    )
                }
            }

            Spacer(Modifier.height(ObsidianSpace.SectionGap))
            Column(modifier = Modifier.staggeredEntrance(delayMillis = 90)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 11.dp, start = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.section_system),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextSecondary,
                    )
                    if (kernelBadgeText.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ObsidianColors.PillBg)
                                .border(1.dp, ObsidianColors.Border, RoundedCornerShape(999.dp))
                                .bounceClick(pressedScale = 0.94f, onClick = onOpenSupportedKernels)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = kernelBadgeText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = ObsidianColors.TextSecondary,
                            )
                            Spacer(Modifier.width(2.dp))
                            top.yukonga.miuix.kmp.basic.Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = ObsidianColors.TextMuted,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                SystemBentoGrid(
                    kernel = shortRelease(state.device.kernelRelease),
                    arch = Build.SUPPORTED_ABIS.firstOrNull().orEmpty().ifBlank { "arm64-v8a" },
                    kmi = extractKmi(state.device.kernelRelease, state.device.socName),
                    firmware = Build.DISPLAY.orEmpty().ifBlank { Build.ID.orEmpty() },
                    onClick = actions::showDeviceInfo,
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        val actionIcon = when {
            state.run.status == RunStatus.Failure -> Icons.Rounded.Refresh
            copy.action == BarAction.Generate -> Icons.Rounded.Tune
            copy.action == BarAction.Shizuku -> Icons.Rounded.Build
            copy.action == BarAction.AutoBuiltin || copy.action == BarAction.RemoveImport -> Icons.Rounded.Refresh
            else -> Icons.Rounded.Bolt
        }
        val buttonLabel = if (state.run.running) {
            stringResource(R.string.action_running)
        } else {
            copy.barLabel
        }
        PrimaryPillButton(
            text = buttonLabel,
            icon = actionIcon,
            enabled = copy.barEnabled && !state.run.running,
            onClick = { dispatch(copy.action, actions) },
            modifier = Modifier
                .staggeredEntrance(delayMillis = 125)
                .padding(horizontal = ObsidianSpace.ScreenH, vertical = 14.dp),
        )
    }
}

private enum class StatusKind { Success, Pending, Action }

private enum class BarAction { Run, Shizuku, Generate, AutoBuiltin, RemoveImport }

private data class StatusCopy(
    val kind: StatusKind,
    val title: String,
    val summary: String?,
    val detail: String?,
    val barLabel: String,
    val action: BarAction,
    val barEnabled: Boolean = true,
)

@Composable
private fun statusCopy(state: SessionState, status: SupportStatus): StatusCopy {
    val source = stringResource(
        if (state.support.importedProfilePresent) R.string.home_source_external
        else R.string.home_source_builtin,
    )
    val module = state.support.module
    val routeName = state.support.selectedRoute ?: state.support.route?.takeIf { it.isNotBlank() }
    val route = when {
        module != null -> stringResource(R.string.module_chain_label)
        routeName == null -> null
        state.support.routeCandidates.firstOrNull { it.name == routeName }?.timer == true ->
            stringResource(R.string.route_choice_timer_label, routeName)
        else -> routeName
    }
    val magisk = module?.let {
        stringResource(
            if (state.support.moduleManager != null) {
                R.string.module_manager_installed
            } else {
                R.string.module_manager_missing
            },
        )
    }
    val detail = listOfNotNull(source, route, magisk).joinToString(" · ")
    val moduleBlocker = if (status == SupportStatus.Ready) moduleBlockerOf(state) else null
    if (moduleBlocker != null) {
        return StatusCopy(
            kind = StatusKind.Action,
            title = stringResource(R.string.module_blocked_title),
            summary = stringResource(
                when (moduleBlocker) {
                    ModuleBlocker.NotBundled -> R.string.module_blocked_not_bundled
                    ModuleBlocker.AssetMissing -> R.string.module_blocked_asset
                    ModuleBlocker.ManagerMissing -> R.string.module_blocked_manager
                },
            ),
            detail = detail,
            barLabel = stringResource(R.string.action_run),
            action = BarAction.Run,
            barEnabled = false,
        )
    }
    return when (status) {
        is SupportStatus.SecurityPatchUnsupported -> StatusCopy(
            kind = StatusKind.Action,
            title = stringResource(R.string.security_patch_unsupported_title),
            summary = stringResource(
                when {
                    status.cutoffMonth <= 8 -> R.string.security_patch_unsupported_summary_aug
                    status.cutoffMonth == 9 -> R.string.security_patch_unsupported_summary_sep
                    else -> R.string.security_patch_unsupported_summary_dec
                },
                status.patchDate,
            ),
            detail = stringResource(
                when {
                    status.cutoffMonth <= 8 -> R.string.security_patch_unsupported_detail_aug
                    status.cutoffMonth == 9 -> R.string.security_patch_unsupported_detail_sep
                    else -> R.string.security_patch_unsupported_detail_dec
                },
            ),
            barLabel = stringResource(R.string.security_patch_unsupported_btn),
            action = BarAction.Run,
            barEnabled = false,
        )

        is SupportStatus.KernelVersionUnsupported -> StatusCopy(
            kind = StatusKind.Action,
            title = stringResource(R.string.kernel_version_unsupported_title),
            summary = stringResource(R.string.kernel_version_unsupported_summary, status.fixedVersion),
            detail = stringResource(R.string.kernel_version_unsupported_detail, shortRelease(status.kernelRelease)),
            barLabel = stringResource(R.string.security_patch_unsupported_btn),
            action = BarAction.Run,
            barEnabled = false,
        )

        is SupportStatus.SocUnsupported -> StatusCopy(
            kind = StatusKind.Action,
            title = stringResource(R.string.soc_unsupported_title),
            summary = stringResource(R.string.soc_unsupported_summary, status.socName),
            detail = stringResource(R.string.soc_unsupported_detail),
            barLabel = stringResource(R.string.security_patch_unsupported_btn),
            action = BarAction.Run,
            barEnabled = false,
        )

        SupportStatus.Ready -> StatusCopy(
            kind = StatusKind.Success,
            title = stringResource(R.string.kernel_supported),
            summary = stringResource(R.string.kernel_profile_ready),
            detail = detail,
            barLabel = stringResource(R.string.action_run),
            action = BarAction.Run,
        )

        is SupportStatus.SharkReady -> StatusCopy(
            kind = StatusKind.Success,
            title = stringResource(R.string.shark_ready_title),
            summary = stringResource(R.string.shark_ready_summary, status.label, status.libName),
            detail = stringResource(R.string.shark_ready_detail),
            barLabel = stringResource(R.string.action_run),
            action = BarAction.Run,
        )

        is SupportStatus.DirtyFragReady -> {
            // 厂商自编译 vendor 内核上，预编译 KMI 模块已证实 insmod 失败
            // （DirtyFrag#227 / Neo8#5）。主按钮不再默认跑这条链，
            // 改为直接进「生成配置」→ 现场 profile → GhostLock。
            val verdict = RootChainPlanner.analyze(
                state.device.kernelRelease,
                android.os.Build.MANUFACTURER.orEmpty(),
            )
            if (verdict.dirtyfragLikelyFutile) StatusCopy(
                kind = StatusKind.Pending,
                title = stringResource(R.string.vendor_kernel_title),
                summary = stringResource(R.string.vendor_kernel_summary, verdict.branch),
                detail = stringResource(R.string.vendor_kernel_detail),
                barLabel = stringResource(R.string.action_generate_and_root),
                action = BarAction.Generate,
            ) else StatusCopy(
                kind = StatusKind.Success,
                title = stringResource(R.string.dirtyfrag_ready_title),
                summary = stringResource(R.string.dirtyfrag_ready_summary, status.kmi),
                detail = stringResource(R.string.dirtyfrag_ready_detail),
                barLabel = stringResource(R.string.action_run),
                action = BarAction.Run,
            )
        }

        is SupportStatus.AccessPending -> StatusCopy(
            kind = StatusKind.Pending,
            title = stringResource(R.string.shizuku_label),
            summary = shizukuLine(status.status, status.installed),
            detail = detail,
            barLabel = stringResource(R.string.home_action_shizuku),
            action = BarAction.Shizuku,
        )

        SupportStatus.SelectionUnusable -> StatusCopy(
            kind = StatusKind.Action,
            title = stringResource(R.string.imported_profile_unusable),
            summary = stringResource(R.string.imported_profile_unusable_summary),
            detail = null,
            barLabel = stringResource(R.string.home_action_remove_import),
            action = BarAction.RemoveImport,
        )

        SupportStatus.Missing -> {
            val layers = state.support.layers
            val selectedBuiltin = layers?.builtinRelease?.takeIf { layers.builtinSelected }
            if (selectedBuiltin != null) {
                StatusCopy(
                    kind = StatusKind.Action,
                    title = stringResource(R.string.home_builtin_override_title),
                    summary = stringResource(
                        R.string.home_builtin_override_summary,
                        selectedBuiltin,
                        shortRelease(state.device.kernelRelease),
                    ),
                    detail = null,
                    barLabel = stringResource(R.string.home_action_auto_match),
                    action = BarAction.AutoBuiltin,
                )
            } else {
                StatusCopy(
                    kind = StatusKind.Action,
                    title = stringResource(R.string.kernel_profile_required),
                    summary = stringResource(R.string.kernel_profile_required_summary),
                    detail = null,
                    barLabel = stringResource(R.string.home_action_generate),
                    action = BarAction.Generate,
                )
            }
        }
    }
}

@Composable
private fun HeroStatusCard(
    state: SessionState,
    status: SupportStatus,
    copy: StatusCopy,
    onViewLog: () -> Unit,
) {
    val runStatus = state.run.status
    val dotColor by animateColorAsState(
        targetValue = when {
            state.run.running -> ObsidianColors.AccentBlue
            runStatus == RunStatus.Failure -> ObsidianColors.AccentCoral
            runStatus == RunStatus.Success -> ObsidianColors.AccentGreen
            copy.kind == StatusKind.Success -> ObsidianColors.AccentGreen
            copy.kind == StatusKind.Pending -> ObsidianColors.AccentAmber
            copy.kind == StatusKind.Action -> ObsidianColors.AccentCoral
            else -> ObsidianColors.TextSecondary
        },
        animationSpec = tween(250),
        label = "dotColor",
    )

    // Breathing status halo animation
    val pulseTransition = rememberInfiniteTransition(label = "statusPulse")
    val haloScale by pulseTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "haloScale",
    )
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.48f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "haloAlpha",
    )

    val displayTitle = when {
        state.run.running -> stringResource(R.string.action_running)
        runStatus == RunStatus.Failure -> stringResource(R.string.run_status_failed)
        runStatus == RunStatus.Success -> stringResource(R.string.run_status_root_active)
        else -> copy.title
    }

    val seg1Color by animateColorAsState(
        targetValue = when {
            runStatus == RunStatus.Failure -> ObsidianColors.TrackNeutral
            copy.kind == StatusKind.Success -> ObsidianColors.AccentGreen
            copy.kind == StatusKind.Pending -> ObsidianColors.AccentAmber
            else -> ObsidianColors.TrackNeutral
        },
        animationSpec = tween(280),
        label = "seg1Color",
    )
    val seg2Color by animateColorAsState(
        targetValue = when {
            state.run.running -> ObsidianColors.AccentBlue
            runStatus == RunStatus.Success -> ObsidianColors.AccentGreen
            runStatus == RunStatus.Failure || copy.kind == StatusKind.Action -> ObsidianColors.AccentCoral
            else -> ObsidianColors.TrackInactive
        },
        animationSpec = tween(280),
        label = "seg2Color",
    )

    var barsMounted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { barsMounted = true }
    val barFill1 by animateFloatAsState(
        targetValue = if (barsMounted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "barFill1",
    )
    val barFill2 by animateFloatAsState(
        targetValue = if (barsMounted) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessVeryLow),
        label = "barFill2",
    )

    val linkColor by animateColorAsState(
        targetValue = when {
            runStatus == RunStatus.Failure || copy.kind == StatusKind.Action -> ObsidianColors.AccentCoral
            runStatus == RunStatus.Success || copy.kind == StatusKind.Success -> ObsidianColors.AccentGreen
            else -> ObsidianColors.TextPrimary
        },
        animationSpec = tween(250),
        label = "linkColor",
    )

    ObsidianCard(
        cornerRadius = ObsidianSpace.CardRadius,
        insideMargin = PaddingValues(ObsidianSpace.CardPad),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .graphicsLayer {
                            scaleX = haloScale
                            scaleY = haloScale
                            alpha = haloAlpha
                        }
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = displayTitle,
                fontSize = 20.5.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.TextWhite,
            )
        }

        copy.summary?.let { summary ->
            Text(
                text = summary,
                fontSize = 13.8.sp,
                lineHeight = 19.sp,
                color = ObsidianColors.TextSecondary,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        copy.detail?.takeIf { it.isNotBlank() }?.let { detail ->
            Text(
                text = detail,
                fontSize = 12.5.sp,
                color = ObsidianColors.TextMuted,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        Spacer(Modifier.height(17.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianColors.TrackInactive),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(barFill1)
                        .clip(RoundedCornerShape(999.dp))
                        .background(seg1Color),
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianColors.TrackInactive),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(barFill2)
                        .clip(RoundedCornerShape(999.dp))
                        .background(seg2Color),
                )
            }
        }

        Spacer(Modifier.height(15.dp))
        Text(
            text = stringResource(R.string.status_view_log),
            fontSize = 14.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = linkColor,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .bounceClick(pressedScale = 0.95f, onClick = onViewLog)
                .padding(vertical = 2.dp),
        )
    }
}

private fun dispatch(action: BarAction, actions: HomeActions) {
    when (action) {
        BarAction.Run -> actions.run()
        BarAction.Shizuku -> actions.statusClick()
        BarAction.Generate -> actions.openGeneration()
        BarAction.AutoBuiltin -> actions.selectBuiltinAuto()
        BarAction.RemoveImport -> actions.clearImport()
    }
}

@Composable
internal fun routeMatrixSummary(state: SessionState): String {
    val selected = state.support.selectedRoute
    val timer = selected != null &&
        state.support.routeCandidates.firstOrNull { it.name == selected }?.timer == true
    if (timer) return stringResource(R.string.route_choice_timer_label, selected)
    val syscall = selected ?: state.support.route.orEmpty()
    val carrier = state.support.selectedCarrier
    return buildString {
        append(stringResource(R.string.route_matrix_ghostlock))
        if (syscall.isNotEmpty()) append(" · ").append(syscall)
        if (carrier != null) {
            append(" · ").append(
                stringResource(
                    if (carrier == RouteCarriers.Compat) {
                        R.string.carrier_choice_compat_label
                    } else {
                        R.string.carrier_choice_native_label
                    },
                ),
            )
        }
    }
}

@Composable
internal fun lastRunSummary(state: SessionState): String = stringResource(
    when (state.run.status) {
        RunStatus.Idle -> R.string.home_run_none
        RunStatus.Running -> R.string.action_running
        RunStatus.Success -> R.string.home_run_done
        RunStatus.Failure -> R.string.home_run_failed
    },
)

@Composable
private fun SystemBentoGrid(
    kernel: String,
    arch: String,
    kmi: String,
    firmware: String,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SystemBentoTile(
                label = stringResource(R.string.tile_kernel),
                value = kernel.ifBlank { "—" },
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
            SystemBentoTile(
                label = stringResource(R.string.tile_arch),
                value = arch.ifBlank { "—" },
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SystemBentoTile(
                label = stringResource(R.string.tile_kmi),
                value = kmi.ifBlank { "—" },
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
            SystemBentoTile(
                label = stringResource(R.string.tile_firmware),
                value = firmware.ifBlank { "—" },
                onClick = onClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SystemBentoTile(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(ObsidianColors.Card)
            .border(1.dp, ObsidianColors.Border, shape)
            .bounceClick(pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 15.dp, vertical = 13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ChipGlyph(
                modifier = Modifier.size(15.dp),
                tint = ObsidianColors.TextSecondary,
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                color = ObsidianColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(9.dp))
        val valueSize = when {
            value.length > 17 -> 13.5.sp
            value.length > 13 -> 15.sp
            else -> 17.sp
        }
        Text(
            text = value,
            fontSize = valueSize,
            fontWeight = FontWeight.Bold,
            color = ObsidianColors.TextWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun shizukuLine(status: ShizukuStatus, installed: Boolean): String = stringResource(
    when {
        status == ShizukuStatus.NOT_RUNNING && !installed -> R.string.shizuku_status_missing
        status == ShizukuStatus.READY -> R.string.shizuku_status_ready
        status == ShizukuStatus.PERMISSION_REQUIRED -> R.string.shizuku_status_permission_required
        status == ShizukuStatus.NOT_RUNNING -> R.string.shizuku_status_not_running
        else -> R.string.shizuku_status_checking
    },
)

internal fun shortRelease(release: String): String =
    release.substringBefore('-').ifBlank { release }

internal fun extractKmi(kernelRelease: String, fallbackSoc: String): String {
    val majorMinor = Regex("^(\\d+\\.\\d+)").find(kernelRelease)?.groupValues?.getOrNull(1)
    val androidTag = Regex("(android\\d+)").find(kernelRelease)?.groupValues?.getOrNull(1)
    return when {
        androidTag != null && majorMinor != null -> "$androidTag-$majorMinor"
        androidTag != null -> androidTag
        fallbackSoc.isNotBlank() -> fallbackSoc
        majorMinor != null -> "GKI $majorMinor"
        else -> "—"
    }
}

@Composable
internal fun secondaryText(): Color =
    MiuixTheme.colorScheme.onSurface.copy(alpha = 0.68f)
