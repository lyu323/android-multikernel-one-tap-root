package com.sesame.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sesame.app.R
import com.sesame.app.domain.model.ShizukuStatus
import com.sesame.app.ui.state.RunSettingsActions
import com.sesame.app.ui.state.SessionState

@Composable
internal fun RunSettingsScreen(
    state: SessionState,
    actions: RunSettingsActions,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianColors.Bg),
    ) {
        ObsidianSubTopBar(
            title = stringResource(R.string.run_settings_title),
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
            ObsidianCard(cornerRadius = 20.dp) {
                ObsidianSwitchRow(
                    icon = Icons.Rounded.Shield,
                    title = stringResource(R.string.safe_mode_label),
                    summary = stringResource(R.string.safe_mode_summary),
                    checked = state.runSettings.safeModeEnabled,
                    onCheckedChange = actions::safeModeChanged,
                )
                ObsidianCardDivider()
                ObsidianSwitchRow(
                    icon = Icons.Rounded.Terminal,
                    title = stringResource(R.string.shizuku_label),
                    summary = stringResource(
                        when {
                            !state.access.shizukuEnabled -> R.string.shizuku_summary
                            state.access.shizukuStatus == ShizukuStatus.READY ->
                                R.string.shizuku_status_ready
                            state.access.shizukuStatus == ShizukuStatus.PERMISSION_REQUIRED ->
                                R.string.shizuku_status_permission_required
                            state.access.shizukuStatus == ShizukuStatus.NOT_RUNNING ->
                                R.string.shizuku_status_not_running
                            else -> R.string.shizuku_status_checking
                        },
                    ),
                    checked = state.access.shizukuEnabled,
                    onCheckedChange = actions::shizukuChanged,
                )
            }

            ObsidianCard(cornerRadius = 20.dp) {
                val tagMode = stringResource(vrKoModeLabelRes(state.runSettings.vrKoTagClear))
                val selinuxMode = stringResource(vrKoModeLabelRes(state.runSettings.vrKoSelinuxBlock))
                ObsidianArrowRow(
                    icon = Icons.Rounded.Security,
                    title = stringResource(R.string.vr_ko_entry_label),
                    summary = stringResource(R.string.vr_ko_entry_summary, tagMode, selinuxMode),
                    onClick = actions::openVrKo,
                )
            }
        }
    }
}
