package com.alif.app.feature.lesson.presentation

import androidx.compose.runtime.Composable
import com.alif.app.core.ui.components.displayName
import com.alif.app.resources.Res
import com.alif.app.resources.ic_cloud_done
import com.alif.app.resources.ic_cloud_off
import com.alif.app.resources.voice_setup_broken_body
import com.alif.app.resources.voice_setup_checksum_body
import com.alif.app.resources.voice_setup_confirm_body
import com.alif.app.resources.voice_setup_connected
import com.alif.app.resources.voice_setup_leave_note
import com.alif.app.resources.voice_setup_network_body
import com.alif.app.resources.voice_setup_not_hosted_body
import com.alif.app.resources.voice_setup_not_now
import com.alif.app.resources.voice_setup_offline
import com.alif.app.resources.voice_setup_offline_body
import com.alif.app.resources.voice_setup_pause
import com.alif.app.resources.voice_setup_paused
import com.alif.app.resources.voice_setup_preparing
import com.alif.app.resources.voice_setup_progress
import com.alif.app.resources.voice_setup_progress_minutes
import com.alif.app.resources.voice_setup_progress_soon
import com.alif.app.resources.voice_setup_ready_body
import com.alif.app.resources.voice_setup_resume
import com.alif.app.resources.voice_setup_retry
import com.alif.app.resources.voice_setup_stage_building
import com.alif.app.resources.voice_setup_stage_downloading
import com.alif.app.resources.voice_setup_stage_gathering
import com.alif.app.resources.voice_setup_stay_note
import com.alif.app.resources.voice_setup_storage_body
import com.alif.app.resources.voice_setup_title_broken
import com.alif.app.resources.voice_setup_title_checksum
import com.alif.app.resources.voice_setup_title_confirm
import com.alif.app.resources.voice_setup_title_downloading
import com.alif.app.resources.voice_setup_title_network
import com.alif.app.resources.voice_setup_title_not_hosted
import com.alif.app.resources.voice_setup_title_offline
import com.alif.app.resources.voice_setup_title_paused
import com.alif.app.resources.voice_setup_title_ready
import com.alif.app.resources.voice_setup_title_storage
import com.alif.app.resources.voice_setup_title_unknown
import com.alif.app.resources.voice_setup_title_verifying
import com.alif.app.resources.voice_setup_unknown_body
import com.alif.app.resources.voice_setup_use_mobile_data
import com.alif.app.resources.voice_setup_verifying_body
import com.alif.app.resources.voice_setup_wait_for_wifi
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** A button's label and the intent it sends. */
internal data class SetupButton(val label: String, val intent: VoiceSetupIntent)

/** The buttons and note under the cards for the current phase. */
internal data class SetupActionSet(val primary: SetupButton?, val secondary: SetupButton?, val note: String?)

/** The learner's teacher by name (Noor or Khurram), for the lines that talk about her or him. */
@Composable
internal fun VoiceSetupState.teacherName(): String = stringResource(teacher.displayName)

@Composable
internal fun VoiceSetupState.title(): String = when (phase) {
    VoiceSetupPhase.PREPARING -> stringResource(Res.string.voice_setup_title_downloading)
    VoiceSetupPhase.DOWNLOADING -> stringResource(stage.title)
    VoiceSetupPhase.PAUSED -> stringResource(Res.string.voice_setup_title_paused)
    VoiceSetupPhase.VERIFYING -> stringResource(Res.string.voice_setup_title_verifying)
    VoiceSetupPhase.READY -> stringResource(Res.string.voice_setup_title_ready)
    VoiceSetupPhase.CONFIRM_MOBILE_DATA -> stringResource(Res.string.voice_setup_title_confirm)
    VoiceSetupPhase.FAILED -> problemTitle()
}

/** The line under the title: MB done, time left, or what to do next. */
@Composable
internal fun VoiceSetupState.detail(): String = when (phase) {
    VoiceSetupPhase.PREPARING -> stringResource(Res.string.voice_setup_preparing)
    VoiceSetupPhase.DOWNLOADING, VoiceSetupPhase.PAUSED -> progressText()
    VoiceSetupPhase.VERIFYING -> stringResource(Res.string.voice_setup_verifying_body)
    VoiceSetupPhase.READY -> stringResource(Res.string.voice_setup_ready_body)
    VoiceSetupPhase.CONFIRM_MOBILE_DATA -> stringResource(Res.string.voice_setup_confirm_body, totalMb)
    VoiceSetupPhase.FAILED -> problemBody()
}

internal fun VoiceSetupState.connectionIcon(): DrawableResource = if (isOffline) Res.drawable.ic_cloud_off else Res.drawable.ic_cloud_done

@Composable
internal fun VoiceSetupState.connectionText(): String = stringResource(
    when {
        isOffline -> Res.string.voice_setup_offline
        phase == VoiceSetupPhase.PAUSED -> Res.string.voice_setup_paused
        else -> Res.string.voice_setup_connected
    },
)

/** The small pill on the night card. */
@Composable
internal fun VoiceSetupState.cardAction(): SetupButton? = when {
    canPause -> SetupButton(stringResource(Res.string.voice_setup_pause), VoiceSetupIntent.Pause)
    canResume -> SetupButton(stringResource(Res.string.voice_setup_resume), VoiceSetupIntent.Resume)
    canRetry -> SetupButton(stringResource(Res.string.voice_setup_retry), VoiceSetupIntent.Retry)
    else -> null
}

/** While it downloads there is nothing to press: only the reassuring note. */
@Composable
internal fun VoiceSetupState.actions(): SetupActionSet = when (phase) {
    VoiceSetupPhase.PREPARING, VoiceSetupPhase.DOWNLOADING, VoiceSetupPhase.VERIFYING, VoiceSetupPhase.PAUSED ->
        SetupActionSet(primary = null, secondary = null, note = waitingNote())
    VoiceSetupPhase.READY -> SetupActionSet(null, null, null)
    VoiceSetupPhase.CONFIRM_MOBILE_DATA -> SetupActionSet(
        primary = SetupButton(stringResource(Res.string.voice_setup_use_mobile_data), VoiceSetupIntent.UseMobileData),
        secondary = SetupButton(stringResource(Res.string.voice_setup_wait_for_wifi), VoiceSetupIntent.WaitForWifi),
        note = null,
    )
    VoiceSetupPhase.FAILED -> SetupActionSet(
        primary = SetupButton(stringResource(Res.string.voice_setup_retry), VoiceSetupIntent.Retry),
        secondary = SetupButton(stringResource(Res.string.voice_setup_not_now), VoiceSetupIntent.Close),
        note = null,
    )
}

@Composable
private fun VoiceSetupState.waitingNote(): String =
    if (canLeaveApp) stringResource(Res.string.voice_setup_leave_note, teacherName()) else stringResource(Res.string.voice_setup_stay_note)

private val SetupStage.title: StringResource
    get() = when (this) {
        SetupStage.DOWNLOADING -> Res.string.voice_setup_stage_downloading
        SetupStage.GATHERING -> Res.string.voice_setup_stage_gathering
        SetupStage.BUILDING -> Res.string.voice_setup_stage_building
    }

@Composable
private fun VoiceSetupState.progressText(): String = when (val minutes = minutesLeft) {
    null -> stringResource(Res.string.voice_setup_progress, doneMb, totalMb)
    0 -> stringResource(Res.string.voice_setup_progress_soon, doneMb, totalMb)
    else -> stringResource(Res.string.voice_setup_progress_minutes, doneMb, totalMb, minutes)
}

@Composable
private fun VoiceSetupState.problemTitle(): String = when (problem) {
    VoiceSetupProblem.OFFLINE -> stringResource(Res.string.voice_setup_title_offline)
    VoiceSetupProblem.STORAGE -> stringResource(Res.string.voice_setup_title_storage)
    VoiceSetupProblem.CHECKSUM -> stringResource(Res.string.voice_setup_title_checksum)
    VoiceSetupProblem.NETWORK -> stringResource(Res.string.voice_setup_title_network)
    VoiceSetupProblem.NOT_HOSTED -> stringResource(Res.string.voice_setup_title_not_hosted, teacherName())
    VoiceSetupProblem.BROKEN_FILE -> stringResource(Res.string.voice_setup_title_broken, teacherName())
    VoiceSetupProblem.UNKNOWN, null -> stringResource(Res.string.voice_setup_title_unknown)
}

@Composable
private fun VoiceSetupState.problemBody(): String = when (problem) {
    VoiceSetupProblem.OFFLINE -> stringResource(Res.string.voice_setup_offline_body, teacherName())
    VoiceSetupProblem.STORAGE -> stringResource(Res.string.voice_setup_storage_body)
    VoiceSetupProblem.CHECKSUM -> stringResource(Res.string.voice_setup_checksum_body)
    VoiceSetupProblem.NETWORK -> stringResource(Res.string.voice_setup_network_body)
    VoiceSetupProblem.NOT_HOSTED -> stringResource(Res.string.voice_setup_not_hosted_body)
    VoiceSetupProblem.BROKEN_FILE -> stringResource(Res.string.voice_setup_broken_body)
    VoiceSetupProblem.UNKNOWN, null -> stringResource(Res.string.voice_setup_unknown_body)
}
