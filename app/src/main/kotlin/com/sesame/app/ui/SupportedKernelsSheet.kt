package com.sesame.app.ui

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.data.DirtyfragStandalone
import com.sesame.app.data.SharkExploits
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Close
import top.yukonga.miuix.kmp.overlay.OverlayBottomSheet

internal enum class KernelEngine(val tag: String) {
    GhostLock("GhostLock"),
    Shark("Shark"),
    DirtyFrag("DirtyFrag"),
}

internal data class KernelEntry(
    val id: String,
    val display: String,
    val branch: String,
    val engine: KernelEngine,
)

internal data class KernelCatalog(
    val allEntries: List<KernelEntry>,
    val branches: List<Pair<String, List<KernelEntry>>>,
    val rangeLabel: String,
)

internal fun loadKernelCatalog(context: Context): KernelCatalog {
    val files = runCatching { context.assets.list("kernel_profiles")?.toList().orEmpty() }
        .getOrDefault(emptyList())
    val ghostlockEntries = files
        .asSequence()
        .filter { it.endsWith(".conf") }
        .filterNot {
            it == "index.conf" ||
                it == "device_defaults.conf" ||
                it.startsWith("execution-") ||
                it.endsWith("-template.conf")
        }
        .map { it.removeSuffix(".conf") }
        .map { release ->
            KernelEntry(
                id = "gl:$release",
                display = release,
                branch = branchOf(release),
                engine = KernelEngine.GhostLock,
            )
        }
        .toList()

    val dirtyfragEntries = DirtyfragStandalone.supportedKmis.map { kmi ->
        KernelEntry(
            id = "df:${kmi.label}",
            display = "${kmi.label} (LKM)",
            branch = kmi.branch,
            engine = KernelEngine.DirtyFrag,
        )
    }

    val sharkEntries = SharkExploits.supportedReleases.map { release ->
        KernelEntry(
            id = "sh:$release",
            display = release,
            branch = branchOf(release),
            engine = KernelEngine.Shark,
        )
    }

    val combined = (dirtyfragEntries + ghostlockEntries + sharkEntries)
        .sortedWith(compareBy({ branchSortKey(it.branch) }, { it.engine.ordinal }, { it.display }))

    val grouped = combined.groupBy { it.branch }
        .entries
        .sortedBy { branchSortKey(it.key) }
        .map { it.key to it.value }

    val range = if (grouped.size >= 2) {
        "${grouped.first().first}–${grouped.last().first}"
    } else {
        grouped.firstOrNull()?.first.orEmpty()
    }
    return KernelCatalog(
        allEntries = combined,
        branches = grouped,
        rangeLabel = range,
    )
}

internal fun branchOf(release: String): String {
    val parts = release.substringBefore('-').split('.')
    return if (parts.size >= 2) "${parts[0]}.${parts[1]}" else release.substringBefore('-')
}

private fun branchSortKey(branch: String): Int {
    val parts = branch.split('.')
    val maj = parts.getOrNull(0)?.toIntOrNull() ?: 99
    val min = parts.getOrNull(1)?.toIntOrNull() ?: 99
    return maj * 1000 + min
}

@Composable
internal fun rememberKernelCatalog(): KernelCatalog {
    val context = LocalContext.current
    return remember(context) { loadKernelCatalog(context) }
}

@Composable
internal fun SupportedKernelsSheet(
    show: Boolean,
    deviceKernel: String,
    catalog: KernelCatalog,
    onDismiss: () -> Unit,
    onGenerateProfile: () -> Unit,
) {
    val deviceBranch = remember(deviceKernel) { branchOf(deviceKernel) }
    val exactGhostlock = remember(deviceKernel, catalog) {
        deviceKernel.isNotBlank() &&
            catalog.allEntries.any { it.engine == KernelEngine.GhostLock && it.display == deviceKernel }
    }
    val sharkMatch = remember(deviceKernel) { SharkExploits.match(deviceKernel) }
    val dirtyfragMatch = remember(deviceKernel) { DirtyfragStandalone.matchKmi(deviceKernel) }
    val branchSupported = remember(deviceBranch, catalog) {
        catalog.branches.any { it.first == deviceBranch }
    }

    var selectedBranch by remember(show, deviceBranch, branchSupported) {
        mutableStateOf(if (branchSupported) deviceBranch else null)
    }

    val visibleItems = remember(selectedBranch, catalog) {
        if (selectedBranch == null) {
            catalog.allEntries
        } else {
            catalog.branches.firstOrNull { it.first == selectedBranch }?.second.orEmpty()
        }
    }

    OverlayBottomSheet(
        show = show,
        title = stringResource(R.string.supported_kernels_title),
        allowDismiss = true,
        onDismissRequest = onDismiss,
        endAction = {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = MiuixIcons.Close,
                    contentDescription = stringResource(R.string.action_close),
                )
            }
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                val statusColor = when {
                    exactGhostlock || sharkMatch != null || dirtyfragMatch != null -> ObsidianColors.AccentGreen
                    branchSupported -> ObsidianColors.AccentAmber
                    else -> ObsidianColors.AccentCoral
                }
                val statusText = when {
                    exactGhostlock -> stringResource(R.string.supported_kernels_exact_match)
                    sharkMatch != null -> stringResource(
                        R.string.supported_kernels_shark_match,
                        sharkMatch.kind.label,
                    )
                    dirtyfragMatch != null -> stringResource(
                        R.string.supported_kernels_dirtyfrag_match,
                        dirtyfragMatch.label,
                    )
                    branchSupported -> stringResource(R.string.supported_kernels_branch_only, deviceBranch)
                    else -> stringResource(R.string.supported_kernels_no_branch)
                }

                ObsidianCard(
                    cornerRadius = 16.dp,
                    backgroundColor = ObsidianColors.Bg,
                    insideMargin = PaddingValues(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = deviceKernel.ifBlank { "—" },
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ObsidianColors.TextWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                        color = ObsidianColors.TextSecondary,
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    BranchFilterChip(
                        label = "${stringResource(R.string.supported_kernels_all)} (${catalog.allEntries.size})",
                        selected = selectedBranch == null,
                        highlightDot = false,
                        onClick = { selectedBranch = null },
                    )
                    catalog.branches.forEach { (branch, list) ->
                        BranchFilterChip(
                            label = "$branch (${list.size})",
                            selected = selectedBranch == branch,
                            highlightDot = branch == deviceBranch,
                            onClick = { selectedBranch = branch },
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                val branchOrder = remember(catalog) {
                    listOf<String?>(null) + catalog.branches.map { it.first }
                }
                AnimatedContent(
                    targetState = selectedBranch,
                    transitionSpec = {
                        val oldIdx = branchOrder.indexOf(initialState)
                        val newIdx = branchOrder.indexOf(targetState)
                        val forward = newIdx >= oldIdx
                        val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                            durationMillis = 240,
                            easing = FastOutSlowInEasing,
                        )
                        val fadeInSpec = tween<Float>(durationMillis = 220, easing = FastOutSlowInEasing)
                        val fadeOutSpec = tween<Float>(durationMillis = 160, easing = FastOutSlowInEasing)
                        val enter = slideInHorizontally(slideSpec) { w ->
                            if (forward) w / 4 else -w / 4
                        } + fadeIn(fadeInSpec)
                        val exit = slideOutHorizontally(slideSpec) { w ->
                            if (forward) -w / 4 else w / 4
                        } + fadeOut(fadeOutSpec)
                        (enter.togetherWith(exit)).using(
                            SizeTransform(clip = true) { _, _ ->
                                tween(durationMillis = 260, easing = FastOutSlowInEasing)
                            },
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = "kernelBranchTransition",
                ) { activeBranch ->
                    val branchItems = remember(activeBranch, catalog) {
                        if (activeBranch == null) {
                            catalog.allEntries
                        } else {
                            catalog.branches.firstOrNull { it.first == activeBranch }?.second.orEmpty()
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 320.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(ObsidianColors.Bg)
                            .border(1.dp, ObsidianColors.Border, RoundedCornerShape(16.dp)),
                        contentPadding = PaddingValues(vertical = 6.dp),
                    ) {
                        items(branchItems, key = { it.id }) { entry ->
                            val isCurrent = (entry.engine == KernelEngine.GhostLock && entry.display == deviceKernel) ||
                                (entry.engine == KernelEngine.Shark && entry.display == deviceKernel) ||
                                (entry.engine == KernelEngine.DirtyFrag && dirtyfragMatch != null && entry.id == "df:${dirtyfragMatch.label}")
                            val badgeColor = when (entry.engine) {
                                KernelEngine.DirtyFrag -> ObsidianColors.AccentBlue
                                KernelEngine.Shark -> ObsidianColors.AccentAmber
                                KernelEngine.GhostLock -> ObsidianColors.TextSecondary
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = entry.display,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrent) ObsidianColors.AccentGreen else ObsidianColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ObsidianColors.Card)
                                        .border(1.dp, ObsidianColors.Border, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = entry.engine.tag,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = badgeColor,
                                    )
                                }
                                if (isCurrent) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ObsidianColors.AccentGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                if (!exactGhostlock && sharkMatch == null && dirtyfragMatch == null) {
                    Spacer(Modifier.height(14.dp))
                    PrimaryPillButton(
                        text = stringResource(R.string.home_generate_profile),
                        icon = Icons.Rounded.Tune,
                        enabled = true,
                        onClick = {
                            onDismiss()
                            onGenerateProfile()
                        },
                    )
                } else {
                    Spacer(Modifier.height(10.dp))
                }
            }
        },
    )
}

@Composable
private fun BranchFilterChip(
    label: String,
    selected: Boolean,
    highlightDot: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ObsidianColors.PrimaryBtnBg else ObsidianColors.Card,
        animationSpec = tween(180),
        label = "chipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) ObsidianColors.PrimaryBtnText else ObsidianColors.TextSecondary,
        animationSpec = tween(180),
        label = "chipFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "chipScale",
    )
    val border = if (selected) Color.Transparent else ObsidianColors.Border
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .bounceClick(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (highlightDot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (selected) ObsidianColors.PrimaryBtnText else ObsidianColors.AccentAmber),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1,
            softWrap = false,
        )
    }
}
