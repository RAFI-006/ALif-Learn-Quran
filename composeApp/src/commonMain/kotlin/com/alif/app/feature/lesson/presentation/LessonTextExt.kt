package com.alif.app.feature.lesson.presentation

import androidx.compose.runtime.Composable
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.resources.Res
import com.alif.app.resources.hint_attempt
import com.alif.app.resources.hint_checking
import com.alif.app.resources.hint_listening
import com.alif.app.resources.hint_passed
import com.alif.app.resources.hint_preparing
import com.alif.app.resources.hint_say
import com.alif.app.resources.hint_unavailable
import com.alif.app.resources.home_step_listen
import com.alif.app.resources.lesson_step_result
import com.alif.app.resources.lesson_step_say
import com.alif.app.resources.lesson_step_write
import com.alif.app.resources.noor_cant_listen
import com.alif.app.resources.noor_checking
import com.alif.app.resources.noor_close
import com.alif.app.resources.noor_excellent
import com.alif.app.resources.noor_getting_ready
import com.alif.app.resources.noor_keep_practising
import com.alif.app.resources.noor_listening
import com.alif.app.resources.noor_mastered
import com.alif.app.resources.noor_mic_needed
import com.alif.app.resources.noor_nothing_heard
import com.alif.app.resources.noor_practise_later
import com.alif.app.resources.noor_something_wrong
import com.alif.app.resources.noor_sounded_like
import com.alif.app.resources.noor_try_again
import com.alif.app.resources.noor_welcome
import com.alif.app.resources.noor_write_demo
import com.alif.app.resources.noor_write_intro
import com.alif.app.resources.noor_writing_good
import com.alif.app.resources.noor_writing_retry
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Noor's caption in the learner's language. */
@Composable
internal fun NoorLine.text(): String = when (this) {
    is NoorLine.Spoken -> text
    is NoorLine.Welcome -> stringResource(Res.string.noor_welcome, letterName)
    NoorLine.GettingReady -> stringResource(Res.string.noor_getting_ready)
    NoorLine.CantListen -> stringResource(Res.string.noor_cant_listen)
    NoorLine.Listening -> stringResource(Res.string.noor_listening)
    NoorLine.Checking -> stringResource(Res.string.noor_checking)
    NoorLine.Excellent -> stringResource(Res.string.noor_excellent)
    is NoorLine.Close -> stringResource(Res.string.noor_close, glyph)
    is NoorLine.SoundedLike -> stringResource(Res.string.noor_sounded_like, glyph, letterName)
    NoorLine.TryAgain -> stringResource(Res.string.noor_try_again)
    NoorLine.NothingHeard -> stringResource(Res.string.noor_nothing_heard)
    NoorLine.PractiseLater -> stringResource(Res.string.noor_practise_later)
    NoorLine.WriteIntro -> stringResource(Res.string.noor_write_intro)
    NoorLine.WriteDemo -> stringResource(Res.string.noor_write_demo)
    NoorLine.WritingGood -> stringResource(Res.string.noor_writing_good)
    NoorLine.WritingRetry -> stringResource(Res.string.noor_writing_retry)
    is NoorLine.Mastered -> stringResource(Res.string.noor_mastered, letterName)
    is NoorLine.KeepPractising -> stringResource(Res.string.noor_keep_practising, letterName)
    NoorLine.SomethingWrong -> stringResource(Res.string.noor_something_wrong)
    NoorLine.MicNeeded -> stringResource(Res.string.noor_mic_needed)
}

/** The line under the mic. */
@Composable
internal fun LessonState.sayHintText(): String = when (sayHint) {
    SayHint.TAP_AND_SAY -> stringResource(Res.string.hint_say, letter.name)
    SayHint.PREPARING -> stringResource(Res.string.hint_preparing, downloadPercent)
    SayHint.UNAVAILABLE -> stringResource(Res.string.hint_unavailable)
    SayHint.LISTENING -> stringResource(Res.string.hint_listening)
    SayHint.CHECKING -> stringResource(Res.string.hint_checking)
    SayHint.ATTEMPT -> stringResource(Res.string.hint_attempt, lastScore ?: 0)
    SayHint.PASSED -> stringResource(Res.string.hint_passed, lastScore ?: 0)
}

internal val LessonStep.label: StringResource
    get() = when (this) {
        LessonStep.LISTEN -> Res.string.home_step_listen
        LessonStep.SAY -> Res.string.lesson_step_say
        LessonStep.WRITE -> Res.string.lesson_step_write
        LessonStep.RESULT -> Res.string.lesson_step_result
    }
