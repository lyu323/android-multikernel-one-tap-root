package com.sesame.app.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MergeType
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.ui.state.AdvancedActions
import com.sesame.app.ui.state.BuiltinActions
import com.sesame.app.ui.state.BuiltinState
import com.sesame.app.ui.state.MeasurementsActions
import com.sesame.app.ui.state.MergePreviewActions
import com.sesame.app.ui.state.ParametersActions
import com.sesame.app.ui.state.SessionState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val ProfileDocsBase =
    "https://github.com/YuKongA/ghostlock-app/blob/main/docs/kernel_profiles/"

private fun profileDocsUrl(): String =
    ProfileDocsBase + if (Locale.getDefault().language == "zh") {
        "PROFILE_SCHEMA_ZH.md"
    } else {
        "PROFILE_SCHEMA.md"
    }

@Composable
private fun ProfileHintBanner(
    text: String,
    modifier: Modifier = Modifier,
    warning: Boolean = false,
    title: String? = null,
) {
    val bg = if (warning) Color(0xFF281A1D) else ObsidianColors.Card
    val border = if (warning) Color(0xFF4F2B31) else ObsidianColors.Border
    val fg = if (warning) ObsidianColors.AccentCoral else ObsidianColors.TextSecondary
    ObsidianCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        backgroundColor = bg,
        borderColor = border,
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (title != null) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (warning) ObsidianColors.AccentCoral else ObsidianColors.TextWhite,
                )
            }
            if (text.isNotBlank()) {
                Text(
                    text = text,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = fg,
                )
            }
        }
    }
}

@Composable
internal fun AdvancedScreen(
    state: SessionState,
    actions: AdvancedActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.advanced_settings),
            onBack = actions::close,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            item(key = "main") {
                ObsidianCard(cornerRadius = 20.dp) {
                    ObsidianArrowRow(
                        icon = Icons.Rounded.Tune,
                        title = stringResource(R.string.run_settings_title),
                        summary = stringResource(R.string.run_settings_summary),
                        onClick = actions::openRunSettings,
                    )
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = stringResource(R.string.manager_label),
                        summary = state.access.selectedManagerPackage
                            ?: stringResource(R.string.manager_summary_auto),
                        onClick = actions::openManagerPicker,
                    )
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.Rounded.Layers,
                        title = stringResource(R.string.parameters),
                        summary = stringResource(R.string.parameters_summary),
                        onClick = actions::openParameters,
                    )
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.Rounded.Analytics,
                        title = stringResource(R.string.measurements_title),
                        summary = stringResource(R.string.measurements_summary),
                        onClick = actions::openMeasurements,
                    )
                }
            }
            item(key = "export") {
                ObsidianCard(cornerRadius = 20.dp) {
                    ObsidianSwitchRow(
                        icon = Icons.Rounded.BugReport,
                        title = stringResource(R.string.debug_kernel_log),
                        summary = stringResource(R.string.debug_kernel_log_summary),
                        checked = state.runSettings.debugKernelLogEnabled,
                        onCheckedChange = actions::debugKernelLogChanged,
                    )
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.Outlined.Info,
                        title = stringResource(R.string.about),
                        summary = stringResource(R.string.about_summary),
                        onClick = actions::showAbout,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ParameterScreen(
    state: SessionState,
    actions: ParametersActions,
) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.parameters),
            onBack = actions::close,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            item(key = "current") {
                ObsidianCard(
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(18.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_source_title),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextSecondary,
                    )
                    Text(
                        text = when {
                            state.support.importedProfilePresent ->
                                stringResource(R.string.profile_kind_external)
                            state.support.hasProfile ->
                                stringResource(R.string.profile_kind_builtin)
                            else -> stringResource(R.string.profile_not_loaded)
                        },
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianColors.TextWhite,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    val detail = listOfNotNull(
                        state.support.release.takeIf { it.isNotBlank() },
                        state.support.module?.let { stringResource(R.string.module_chain_label) }
                            ?: state.support.route?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    if (detail.isNotEmpty()) {
                        Text(
                            text = detail,
                            fontSize = 13.sp,
                            color = ObsidianColors.TextSecondary,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    if (state.support.layers?.externalError != null) {
                        Text(
                            text = stringResource(R.string.profile_external_unusable),
                            fontSize = 13.sp,
                            color = ObsidianColors.AccentAmber,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            item(key = "builtin") {
                ObsidianCard(cornerRadius = 20.dp) {
                    ObsidianArrowRow(
                        icon = Icons.Rounded.Storage,
                        title = stringResource(R.string.load_builtin_profile),
                        summary = stringResource(R.string.load_builtin_summary),
                        onClick = actions::openBuiltin,
                    )
                    ObsidianCardDivider()
                    ObsidianArrowRow(
                        icon = Icons.Rounded.MenuBook,
                        title = stringResource(R.string.profile_docs),
                        summary = stringResource(R.string.profile_docs_summary),
                        onClick = { uriHandler.openUri(profileDocsUrl()) },
                    )
                }
            }
            state.support.module?.let { module ->
                item(key = "module") {
                    val blocker = moduleBlockerOf(state)
                    ObsidianCard(
                        cornerRadius = 20.dp,
                        insideMargin = PaddingValues(18.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.module_chain_label),
                            fontSize = 12.sp,
                            color = ObsidianColors.TextSecondary,
                        )
                        Text(
                            text = module.asset.substringAfterLast('/'),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.TextWhite,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Text(
                            text = stringResource(
                                R.string.module_asset_sha,
                                module.assetSha256.take(16) + "…",
                            ),
                            fontSize = 13.sp,
                            color = ObsidianColors.TextSecondary,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        Text(
                            text = stringResource(
                                when (blocker) {
                                    ModuleBlocker.NotBundled -> R.string.module_blocked_not_bundled
                                    ModuleBlocker.AssetMissing -> R.string.module_blocked_asset
                                    ModuleBlocker.ManagerMissing -> R.string.module_blocked_manager
                                    null -> R.string.module_manager_installed
                                },
                            ),
                            fontSize = 13.sp,
                            color = if (blocker != null) ObsidianColors.AccentAmber else ObsidianColors.AccentGreen,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            if (state.support.hasProfile) {
                item(key = "actions") {
                    if (state.support.module != null) {
                        ProfileHintBanner(text = stringResource(R.string.module_export_note))
                    } else {
                        PrimaryPillButton(
                            text = stringResource(R.string.override_export),
                            icon = Icons.Rounded.IosShare,
                            enabled = true,
                            onClick = actions::exportProfile,
                        )
                    }
                }
            }
            if (state.support.importedProfilePresent) {
                item(key = "danger") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF281A1D))
                            .border(1.dp, Color(0xFF4F2B31), RoundedCornerShape(16.dp))
                            .clickable { actions.clearExternalProfile() },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = ObsidianColors.AccentCoral,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.clear_external_profile),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.AccentCoral,
                        )
                    }
                }
            }
        }
    }
}

private fun formatProfileTime(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(millis))

@Composable
internal fun BuiltinProfileScreen(
    state: SessionState,
    builtin: BuiltinState,
    actions: BuiltinActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.load_builtin_profile),
            onBack = actions::onCloseBuiltinProfiles,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            item(key = "local-kernel") {
                ProfileHintBanner(
                    text = stringResource(R.string.local_kernel, state.device.kernelRelease),
                )
            }
            if (state.support.activeBuiltinProfile == null &&
                !state.support.importedProfilePresent &&
                !state.support.hasProfile
            ) {
                item(key = "auto-no-match") {
                    ProfileHintBanner(
                        text = stringResource(R.string.builtin_auto_no_match),
                        warning = true,
                    )
                }
            }
            item(key = "auto") {
                BuiltinProfileRow(
                    title = stringResource(R.string.load_builtin_auto),
                    selected = !state.support.importedProfilePresent &&
                        state.support.activeBuiltinProfile == null,
                    onClick = { actions.onSelectBuiltinProfile(null) },
                )
            }
            if (builtin.templates.isNotEmpty()) {
                item(key = "templates-title") {
                    Text(
                        text = stringResource(R.string.templates_section),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp, start = 2.dp),
                    )
                }
                items(builtin.templates, key = { "template:$it" }) { release ->
                    BuiltinProfileRow(
                        title = release,
                        selected = !state.support.importedProfilePresent &&
                            state.support.activeBuiltinProfile == release,
                        onClick = { actions.onSelectBuiltinProfile(release) },
                    )
                }
            }
            if (builtin.releases.isNotEmpty()) {
                item(key = "kernels-title") {
                    Text(
                        text = stringResource(R.string.kernels_section),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextSecondary,
                        modifier = Modifier.padding(top = 8.dp, start = 2.dp),
                    )
                }
                items(builtin.releases, key = { "kernel:$it" }) { release ->
                    val applicable = release == state.device.kernelRelease
                    BuiltinProfileRow(
                        title = release,
                        subtitle = if (applicable) null else stringResource(R.string.builtin_not_applicable),
                        selected = !state.support.importedProfilePresent &&
                            state.support.activeBuiltinProfile == release,
                        onClick = { actions.onSelectBuiltinProfile(release) },
                    )
                }
            }
        }
    }
}

@Composable
private fun BuiltinProfileRow(
    title: String,
    subtitle: String? = null,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (selected) ObsidianColors.PrimaryBtnBg else ObsidianColors.Border
    ObsidianCard(
        cornerRadius = 16.dp,
        borderColor = borderColor,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = ObsidianColors.TextWhite,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = ObsidianColors.TextMuted,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (selected) ObsidianColors.PrimaryBtnBg else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (selected) ObsidianColors.PrimaryBtnBg else ObsidianColors.BorderStrong,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = ObsidianColors.PrimaryBtnText,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun MeasurementsScreen(
    state: SessionState,
    actions: MeasurementsActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.measurements_title),
            onBack = actions::close,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            item(key = "readonly") {
                ProfileHintBanner(text = stringResource(R.string.measurements_readonly))
            }
            item(key = "merge") {
                ObsidianCard(cornerRadius = 20.dp) {
                    ObsidianArrowRow(
                        icon = Icons.Rounded.MergeType,
                        title = stringResource(R.string.merge_review),
                        summary = stringResource(R.string.measurements_merge_summary),
                        onClick = actions::openMerge,
                    )
                }
            }
            if (state.measurements.measuredKernels.isEmpty()) {
                item(key = "empty") {
                    ProfileHintBanner(text = stringResource(R.string.measurements_empty))
                }
            }
            items(state.measurements.measuredKernels, key = { it.release }) { kernel ->
                ObsidianCard(
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = kernel.release,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.TextWhite,
                        )
                        Text(
                            text = stringResource(
                                R.string.measurement_updated,
                                formatProfileTime(kernel.updatedAt),
                            ),
                            fontSize = 13.sp,
                            color = ObsidianColors.TextSecondary,
                        )
                        kernel.facts.forEach { fact ->
                            Text(
                                text = "${fact.key} = ${fact.value}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianColors.TextWhite,
                            )
                            Text(
                                text = stringResource(R.string.measurement_source, fact.source),
                                fontSize = 12.sp,
                                color = ObsidianColors.TextSecondary,
                            )
                            Text(
                                text = stringResource(R.string.measurement_evidence, fact.evidence),
                                fontSize = 12.sp,
                                color = ObsidianColors.TextMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun MergePreviewScreen(
    state: SessionState,
    actions: MergePreviewActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.merge_preview_title),
            onBack = actions::close,
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpace.CardGap),
        ) {
            item(key = "summary") {
                ProfileHintBanner(text = stringResource(R.string.merge_preview_summary))
            }
            items(state.measurements.mergeRows, key = { it.path }) { row ->
                ObsidianCard(
                    cornerRadius = 20.dp,
                    insideMargin = PaddingValues(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = row.path,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.TextWhite,
                        )
                        Text(
                            text = "${stringResource(R.string.merge_profile_value)}: ${row.profileValue ?: "—"}  →  ${stringResource(R.string.merge_measured_value)}: ${row.measuredValue}",
                            fontSize = 13.sp,
                            color = ObsidianColors.AccentGreen,
                        )
                        Text(
                            text = stringResource(R.string.measurement_evidence, row.evidence),
                            fontSize = 12.sp,
                            color = ObsidianColors.TextSecondary,
                        )
                    }
                }
            }
            item(key = "export") {
                PrimaryPillButton(
                    text = stringResource(R.string.merge_export),
                    icon = Icons.Rounded.IosShare,
                    enabled = true,
                    onClick = actions::exportMerged,
                )
            }
        }
    }
}
