package com.sesame.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.sesame.app.BuildConfig
import com.sesame.app.R
import kotlinx.coroutines.delay
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.darkColorScheme

internal enum class MainTab { Home, Logs, Tools, Settings }

internal object ObsidianSpace {
    val ScreenH = 18.dp
    val ScreenTop = 16.dp
    val CardGap = 12.dp
    val SectionGap = 18.dp
    val CardPad = 18.dp
    val CardRadius = 20.dp
    val InnerRadius = 14.dp
    val ButtonRadius = 15.dp
}

internal object ObsidianColors {
    val Bg = Color(0xFF0E0F12)
    val Card = Color(0xFF16181D)
    val CardElevated = Color(0xFF1D2028)
    val IconBoxBg = Color(0xFF1E222B)
    val IconBoxBorder = Color(0xFF2A2F3B)
    val Border = Color(0xFF252830)
    val BorderStrong = Color(0xFF2E333F)
    val Divider = Color(0xFF1E2129)
    val PillBg = Color(0xFF1B1E25)
    val StatusPillBg = Color(0xFF242832)
    val TextPrimary = Color(0xFFF3F4F6)
    val TextWhite = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9CA3AF)
    val TextMuted = Color(0xFF7C818C)
    val AccentCoral = Color(0xFFF87171)
    val AccentGreen = Color(0xFF4ADE80)
    val AccentBlue = Color(0xFF60A5FA)
    val AccentAmber = Color(0xFFFBBF24)
    val TrackInactive = Color(0xFF2A2E39)
    val TrackNeutral = Color(0xFF8E929B)
    val PrimaryBtnBg = Color(0xFFF3F4F6)
    val PrimaryBtnDisabledBg = Color(0xFF262A34)
    val PrimaryBtnText = Color(0xFF0E0F12)
    val PrimaryBtnDisabledText = Color(0xFF6B7280)
}

/** Locks fontScale to <= 1.0f against OS font-inflation while keeping crisp native density. */
@Composable
internal fun CompactScaleProvider(content: @Composable () -> Unit) {
    val base = LocalDensity.current
    val balanced = remember(base) {
        Density(
            density = base.density * 0.97f,
            fontScale = base.fontScale.coerceIn(0.95f, 1.0f),
        )
    }
    CompositionLocalProvider(LocalDensity provides balanced, content = content)
}

/** Tactile spring press-down feedback on touch. */
internal fun Modifier.bounceClick(
    enabled: Boolean = true,
    pressedScale: Float = 0.965f,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "bounceScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick,
        )
}

/** Smooth staggered entrance (fade + slide up) when a screen mounts. */
internal fun Modifier.staggeredEntrance(delayMillis: Int = 0): Modifier = composed {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "entranceAlpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else 28f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "entranceY",
    )
    this.graphicsLayer {
        this.alpha = alpha
        this.translationY = offsetY
    }
}

internal fun obsidianColorScheme(): Colors = darkColorScheme(
    primary = ObsidianColors.PrimaryBtnBg,
    onPrimary = ObsidianColors.PrimaryBtnText,
    primaryVariant = Color(0xFFE5E7EB),
    onPrimaryVariant = ObsidianColors.PrimaryBtnText,
    disabledPrimary = ObsidianColors.PrimaryBtnDisabledBg,
    disabledOnPrimary = ObsidianColors.PrimaryBtnDisabledText,
    disabledPrimaryButton = ObsidianColors.PrimaryBtnDisabledBg,
    disabledOnPrimaryButton = ObsidianColors.PrimaryBtnDisabledText,
    background = ObsidianColors.Bg,
    onBackground = ObsidianColors.TextPrimary,
    onBackgroundVariant = ObsidianColors.TextSecondary,
    surface = ObsidianColors.Card,
    onSurface = ObsidianColors.TextPrimary,
    surfaceVariant = ObsidianColors.Card,
    onSurfaceSecondary = ObsidianColors.TextSecondary,
    onSurfaceVariantSummary = ObsidianColors.TextSecondary,
    onSurfaceVariantActions = ObsidianColors.TextSecondary,
    disabledOnSecondaryVariant = ObsidianColors.TextMuted,
    outline = ObsidianColors.Border,
    dividerLine = ObsidianColors.Divider,
    surfaceContainer = ObsidianColors.Card,
    onSurfaceContainer = ObsidianColors.TextPrimary,
    onSurfaceContainerVariant = ObsidianColors.TextSecondary,
    surfaceContainerHigh = ObsidianColors.CardElevated,
    onSurfaceContainerHigh = ObsidianColors.TextPrimary,
    surfaceContainerHighest = Color(0xFF262A34),
    onSurfaceContainerHighest = ObsidianColors.TextWhite,
    secondaryContainer = ObsidianColors.CardElevated,
    onSecondaryContainer = ObsidianColors.TextPrimary,
    tertiaryContainer = Color(0xFF2A2024),
    onTertiaryContainer = ObsidianColors.AccentCoral,
    errorContainer = Color(0xFF2C1B1E),
    onErrorContainer = ObsidianColors.AccentCoral,
)

@Composable
internal fun ObsidianCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = ObsidianSpace.CardRadius,
    borderColor: Color = ObsidianColors.Border,
    backgroundColor: Color = ObsidianColors.Card,
    insideMargin: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, shape),
        cornerRadius = cornerRadius,
        colors = CardDefaults.defaultColors(
            color = backgroundColor,
            contentColor = ObsidianColors.TextPrimary,
        ),
        insideMargin = insideMargin,
        content = content,
    )
}

@Composable
internal fun ChipGlyph(
    modifier: Modifier = Modifier.size(14.dp),
    tint: Color = ObsidianColors.TextSecondary,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        val bodyLeft = w * 0.22f
        val bodyTop = h * 0.22f
        val bodySize = w * 0.56f
        drawRoundRect(
            color = tint,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodySize, bodySize),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = stroke,
        )
        val coreLeft = w * 0.38f
        val coreSize = w * 0.24f
        drawRoundRect(
            color = tint,
            topLeft = Offset(coreLeft, coreLeft),
            size = Size(coreSize, coreSize),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = stroke,
        )
        val pins = floatArrayOf(0.34f, 0.50f, 0.66f)
        for (p in pins) {
            val pos = w * p
            drawLine(tint, Offset(pos, h * 0.07f), Offset(pos, bodyTop), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(pos, bodyTop + bodySize), Offset(pos, h * 0.93f), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(w * 0.07f, pos), Offset(bodyLeft, pos), stroke.width, StrokeCap.Round)
            drawLine(tint, Offset(bodyLeft + bodySize, pos), Offset(w * 0.93f, pos), stroke.width, StrokeCap.Round)
        }
    }
}

@Composable
internal fun ObsidianSubTopBar(
    title: String,
    onBack: () -> Unit,
    endAction: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianColors.Bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ObsidianColors.PillBg)
                    .border(1.dp, ObsidianColors.Border, CircleShape)
                    .bounceClick(pressedScale = 0.90f, onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                    tint = ObsidianColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = title,
                fontSize = 18.5.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (endAction != null) {
                Spacer(Modifier.width(8.dp))
                endAction()
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ObsidianColors.Divider),
        )
    }
}

@Composable
internal fun RootTopHeader(
    onGenerateProfile: () -> Unit,
    onLoadProfile: () -> Unit,
    onDeviceInfo: () -> Unit,
    onAbout: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianColors.Bg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(start = 20.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 19.5.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.TextWhite,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(ObsidianColors.PillBg)
                    .border(1.dp, ObsidianColors.Border, RoundedCornerShape(999.dp))
                    .padding(horizontal = 11.dp, vertical = 4.dp),
            ) {
                Text(
                    text = BuildConfig.VERSION_NAME,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ObsidianColors.TextSecondary,
                )
            }
            Spacer(Modifier.width(4.dp))
            Box {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .bounceClick(pressedScale = 0.88f) { menuOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = null,
                        tint = ObsidianColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (menuOpen) {
                    Popup(
                        alignment = Alignment.TopEnd,
                        offset = IntOffset(-14, 96),
                        onDismissRequest = { menuOpen = false },
                        properties = PopupProperties(focusable = true),
                    ) {
                        Column(
                            modifier = Modifier
                                .staggeredEntrance()
                                .width(IntrinsicSize.Max)
                                .clip(RoundedCornerShape(15.dp))
                                .background(ObsidianColors.CardElevated)
                                .border(1.dp, ObsidianColors.BorderStrong, RoundedCornerShape(15.dp))
                                .padding(vertical = 5.dp),
                        ) {
                            PopupMenuRow(
                                icon = Icons.Rounded.Tune,
                                label = stringResource(R.string.home_generate_profile),
                            ) {
                                menuOpen = false
                                onGenerateProfile()
                            }
                            PopupMenuRow(
                                icon = Icons.Rounded.FolderOpen,
                                label = stringResource(R.string.load_config_title),
                            ) {
                                menuOpen = false
                                onLoadProfile()
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .height(1.dp)
                                    .background(ObsidianColors.Border),
                            )
                            PopupMenuRow(
                                icon = Icons.Rounded.Smartphone,
                                label = stringResource(R.string.home_device_info_title),
                            ) {
                                menuOpen = false
                                onDeviceInfo()
                            }
                            PopupMenuRow(
                                icon = Icons.Outlined.Info,
                                label = stringResource(R.string.about),
                            ) {
                                menuOpen = false
                                onAbout()
                            }
                        }
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ObsidianColors.Divider),
        )
    }
}

@Composable
private fun PopupMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ObsidianColors.TextSecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = ObsidianColors.TextPrimary,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
internal fun ObsidianArrowRow(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    trailingText: String? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianColors.IconBoxBg)
                    .border(1.dp, ObsidianColors.IconBoxBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ObsidianColors.TextPrimary,
                    modifier = Modifier.size(17.5.dp),
                )
            }
            Spacer(Modifier.width(13.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianColors.TextWhite,
            )
            if (!summary.isNullOrBlank()) {
                Text(
                    text = summary,
                    fontSize = 12.8.sp,
                    lineHeight = 17.5.sp,
                    color = ObsidianColors.TextSecondary,
                    modifier = Modifier.padding(top = 2.5.dp),
                )
            }
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                fontSize = 12.8.sp,
                fontWeight = FontWeight.Medium,
                color = ObsidianColors.TextSecondary,
            )
        }
        Spacer(Modifier.width(5.dp))
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = ObsidianColors.TextMuted,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
internal fun ObsidianSwitchRow(
    title: String,
    summary: String? = null,
    icon: ImageVector? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(pressedScale = 0.985f) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 13.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianColors.IconBoxBg)
                    .border(1.dp, ObsidianColors.IconBoxBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ObsidianColors.TextPrimary,
                    modifier = Modifier.size(17.5.dp),
                )
            }
            Spacer(Modifier.width(13.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianColors.TextWhite,
            )
            if (!summary.isNullOrBlank()) {
                Text(
                    text = summary,
                    fontSize = 12.8.sp,
                    lineHeight = 17.5.sp,
                    color = ObsidianColors.TextSecondary,
                    modifier = Modifier.padding(top = 2.5.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        ObsidianToggle(checked = checked)
    }
}

@Composable
internal fun ObsidianToggle(checked: Boolean) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) ObsidianColors.PrimaryBtnBg else Color(0xFF232732),
        animationSpec = tween(200),
        label = "trackColor",
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) ObsidianColors.PrimaryBtnText else Color(0xFF8E94A2),
        animationSpec = tween(200),
        label = "thumbColor",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 21.dp else 3.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "thumbOffset",
    )
    val borderColor = if (checked) Color.Transparent else ObsidianColors.BorderStrong
    Box(
        modifier = Modifier
            .width(43.dp)
            .height(25.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp)),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(19.dp)
                .clip(CircleShape)
                .background(thumbColor),
        )
    }
}

@Composable
internal fun ObsidianCardDivider(indented: Boolean = true) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (indented) 64.dp else 16.dp, end = 16.dp)
            .height(1.dp)
            .background(ObsidianColors.Divider),
    )
}

@Composable
internal fun ObsidianDialogButton(
    text: String,
    primary: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(13.dp)
    val bg = when {
        !enabled -> ObsidianColors.PrimaryBtnDisabledBg
        primary -> ObsidianColors.PrimaryBtnBg
        else -> ObsidianColors.CardElevated
    }
    val fg = when {
        !enabled -> ObsidianColors.PrimaryBtnDisabledText
        primary -> ObsidianColors.PrimaryBtnText
        else -> ObsidianColors.TextPrimary
    }
    val borderColor = if (!primary && enabled) ObsidianColors.BorderStrong else Color.Transparent
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .bounceClick(enabled = enabled, pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun PrimaryPillButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    val bg by animateColorAsState(
        targetValue = if (enabled) ObsidianColors.PrimaryBtnBg else ObsidianColors.PrimaryBtnDisabledBg,
        animationSpec = tween(180),
        label = "pillBtnBg",
    )
    val fg by animateColorAsState(
        targetValue = if (enabled) ObsidianColors.PrimaryBtnText else ObsidianColors.PrimaryBtnDisabledText,
        animationSpec = tween(180),
        label = "pillBtnFg",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(bg)
            .bounceClick(enabled = enabled, pressedScale = 0.96f, onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(19.dp),
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = text,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun RootBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ObsidianColors.Bg)
            .navigationBarsPadding(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ObsidianColors.Divider),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavTabItem(
                label = stringResource(R.string.tab_home),
                icon = if (selectedTab == MainTab.Home) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = selectedTab == MainTab.Home,
                onClick = { onSelectTab(MainTab.Home) },
                modifier = Modifier.weight(1f),
            )
            NavTabItem(
                label = stringResource(R.string.tab_logs),
                icon = if (selectedTab == MainTab.Logs) Icons.Rounded.Description else Icons.Outlined.Description,
                selected = selectedTab == MainTab.Logs,
                onClick = { onSelectTab(MainTab.Logs) },
                modifier = Modifier.weight(1f),
            )
            NavTabItem(
                label = stringResource(R.string.tab_tools),
                icon = if (selectedTab == MainTab.Tools) Icons.Rounded.Extension else Icons.Outlined.Extension,
                selected = selectedTab == MainTab.Tools,
                onClick = { onSelectTab(MainTab.Tools) },
                modifier = Modifier.weight(1f),
            )
            NavTabItem(
                label = stringResource(R.string.tab_settings),
                icon = if (selectedTab == MainTab.Settings) Icons.Rounded.Settings else Icons.Outlined.Settings,
                selected = selectedTab == MainTab.Settings,
                onClick = { onSelectTab(MainTab.Settings) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(
        targetValue = if (selected) ObsidianColors.TextWhite else ObsidianColors.TextMuted,
        animationSpec = tween(200),
        label = "navTint",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "navIconScale",
    )
    Column(
        modifier = modifier
            .bounceClick(pressedScale = 0.90f, onClick = onClick)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier
                .size(23.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.8.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = tint,
            maxLines = 1,
        )
    }
}
