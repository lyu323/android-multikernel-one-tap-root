package com.sesame.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sesame.app.R
import com.sesame.app.ui.state.GenerationActions
import com.sesame.app.ui.state.GenerationState
import com.sesame.app.ui.state.SessionState
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text

@Composable
internal fun GenerationScreen(
    state: SessionState,
    generation: GenerationState,
    actions: GenerationActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.home_generate_profile),
            onBack = actions::onCloseGeneration,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = ObsidianSpace.ScreenH, vertical = ObsidianSpace.ScreenTop),
        ) {
            Box(modifier = Modifier.staggeredEntrance(delayMillis = 0)) {
                StepRow(generation.step)
            }
            Spacer(Modifier.height(14.dp))
            Column(modifier = Modifier.staggeredEntrance(delayMillis = 55)) {
                when (generation.step) {
                    GenerationStep.Idle -> SourceStep(actions)
                    GenerationStep.Parsing -> ParsingStep(state)
                    GenerationStep.Confirm -> ConfirmStep()
                    GenerationStep.Save -> SaveStep(actions)
                    GenerationStep.Failed -> FailedStep(state, actions)
                }
            }
        }
    }
}

private fun GhostlockLogLine.displayText(): String = text
    .removePrefix("<-> ")
    .removePrefix("<b> ")
    .removePrefix("<s> ")
    .removePrefix("<k> ")
    .trimEnd('\r', '\n')

@Composable
private fun StepRow(step: GenerationStep) {
    val current = when (step) {
        GenerationStep.Idle -> 0
        GenerationStep.Parsing -> 1
        GenerationStep.Confirm -> 2
        GenerationStep.Save -> 3
        GenerationStep.Failed -> -1
    }
    val labels = listOf(
        R.string.gen_step_source,
        R.string.gen_step_parse,
        R.string.gen_step_confirm,
        R.string.gen_step_save,
    )
    ObsidianCard(
        cornerRadius = 18.dp,
        insideMargin = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            labels.forEachIndexed { index, labelRes ->
                val active = index == current
                val done = current > index
                val circleBg = when {
                    active -> ObsidianColors.PrimaryBtnBg
                    done -> ObsidianColors.AccentGreen
                    else -> ObsidianColors.PillBg
                }
                val circleFg = when {
                    active || done -> ObsidianColors.PrimaryBtnText
                    else -> ObsidianColors.TextMuted
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(circleBg)
                            .border(
                                width = 1.dp,
                                color = if (active || done) circleBg else ObsidianColors.BorderStrong,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (done) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = circleFg,
                                modifier = Modifier.size(15.dp),
                            )
                        } else {
                            Text(
                                text = (index + 1).toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = circleFg,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(labelRes),
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) ObsidianColors.TextWhite else ObsidianColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceStep(actions: GenerationActions) {
    ObsidianCard(cornerRadius = 20.dp) {
        ObsidianArrowRow(
            icon = Icons.Rounded.CloudDownload,
            title = stringResource(R.string.action_parse_ota),
            summary = stringResource(R.string.parse_url_hint),
            onClick = actions::onParseOta,
        )
        ObsidianCardDivider()
        ObsidianArrowRow(
            icon = Icons.Rounded.SdStorage,
            title = stringResource(R.string.action_parse),
            summary = stringResource(R.string.gen_local_summary),
            onClick = actions::onParseImage,
        )
    }
    Text(
        text = stringResource(R.string.gen_source_hint),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = ObsidianColors.TextSecondary,
        modifier = Modifier.padding(top = 14.dp, start = 4.dp, end = 4.dp),
    )
}

@Composable
private fun ParsingStep(state: SessionState) {
    ObsidianCard(
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(18.dp),
    ) {
        Column {
            Text(
                text = stringResource(R.string.gen_parsing),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianColors.TextWhite,
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianColors.Bg)
                    .border(1.dp, ObsidianColors.Border, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                state.run.logLines.takeLast(5).forEach { line ->
                    Text(
                        text = line.displayText(),
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ObsidianColors.TextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmStep() {
    ObsidianCard(
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(18.dp),
    ) {
        Text(
            text = stringResource(R.string.gen_confirm_hint),
            fontSize = 14.sp,
            color = ObsidianColors.TextSecondary,
        )
    }
}

@Composable
private fun SaveStep(actions: GenerationActions) {
    ObsidianCard(
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(18.dp),
    ) {
        Column {
            Text(
                text = stringResource(R.string.gen_generated),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.TextWhite,
            )
            Text(
                text = stringResource(R.string.gen_save_hint),
                fontSize = 14.sp,
                color = ObsidianColors.TextSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
            Spacer(Modifier.height(16.dp))
            PrimaryPillButton(
                text = stringResource(R.string.gen_save),
                icon = Icons.Rounded.SaveAlt,
                enabled = true,
                onClick = actions::onSaveGeneratedProfile,
            )
        }
    }
}

@Composable
private fun FailedStep(state: SessionState, actions: GenerationActions) {
    ObsidianCard(
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(18.dp),
    ) {
        Column {
            Text(
                text = stringResource(R.string.parse_failed),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ObsidianColors.AccentCoral,
            )
            Text(
                text = stringResource(R.string.gen_failed_hint),
                fontSize = 14.sp,
                color = ObsidianColors.TextSecondary,
                modifier = Modifier.padding(top = 6.dp),
            )
            state.run.logLines.takeLast(12).takeIf { it.isNotEmpty() }?.let { lines ->
                Text(
                    text = lines.joinToString("\n") { it.displayText() },
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    color = ObsidianColors.TextMuted,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ObsidianColors.Bg)
                        .padding(10.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ObsidianDialogButton(
                    text = stringResource(R.string.dialog_dismiss),
                    primary = false,
                    onClick = actions::onCloseGeneration,
                    modifier = Modifier.weight(1f),
                )
                ObsidianDialogButton(
                    text = stringResource(R.string.gen_retry),
                    primary = true,
                    onClick = actions::onRestartGeneration,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
