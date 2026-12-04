package com.alif.app.feature.lesson.domain

import com.alif.app.core.audio.Earcon
import com.alif.app.core.audio.EarconPlayer
import com.alif.app.core.common.AppConfig
import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.newId
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.model.VoiceRecording
import com.alif.app.core.domain.repository.ProgressRepository
import com.alif.app.core.platform.currentTimeMillis
import com.alif.app.ml.PronunciationEngine
import com.alif.app.ml.audio.AudioRecorder
import com.alif.app.ml.scoring.PronunciationResult
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Make sure the model is downloaded + loaded before the Say step (progress via engine.state). */
class PrepareModelUseCase(private val engine: PronunciationEngine) {
    suspend operator fun invoke(): AppResult<Unit> =
        runCatchingApp({ AppError.Model(it.message) }) { engine.ensureReady() }
}

/**
 * Record one utterance → score it on device. Saves the attempt; the audio itself is kept only in the
 * beta, for training ([SaveRecordingUseCase] checks the `uploadVoiceRecordings` flag).
 * A rising chime plays before the mic opens (and has finished, so it is never recorded); a falling chime
 * plays as soon as the mic closes, while scoring runs.
 * [onLevel] gets the mic level while recording; [onScoring] runs once recording ends and scoring starts.
 */
class RecordAndScoreUseCase(
    private val recorder: AudioRecorder,
    private val engine: PronunciationEngine,
    private val progress: ProgressRepository,
    private val earcons: EarconPlayer,
    private val saveRecording: SaveRecordingUseCase,
) {
    suspend operator fun invoke(
        glyph: String,
        onLevel: (Float) -> Unit = {},
        onScoring: () -> Unit = {},
    ): AppResult<PronunciationResult> =
        runCatchingApp({ AppError.Model(it.message) }) {
            earcons.play(Earcon.LISTEN_START)
            val samples = recorder.recordUtterance(onLevel = onLevel)
            coroutineScope {
                launch { earcons.play(Earcon.LISTEN_END) }
                samples?.let { score(glyph, it, onScoring) } ?: NOTHING_HEARD
            }
        }

    private suspend fun score(glyph: String, samples: FloatArray, onScoring: () -> Unit): PronunciationResult {
        onScoring()
        val result = engine.score(glyph, samples)
        if (!result.nothingHeard) save(result.toAttempt(glyph), samples)
        return result
    }

    private suspend fun save(attempt: Attempt, samples: FloatArray) {
        progress.saveAttempt(attempt)
        saveRecording(attempt.toRecording(samples))
    }

    private fun PronunciationResult.toAttempt(glyph: String) = Attempt(
        glyph = glyph, step = LessonStep.SAY, score = score, passed = passed,
        heard = heard, soundedLike = soundedLike,
        modelVersion = AppConfig.MODEL_VERSION, scorerVersion = AppConfig.SCORER_VERSION,
        createdAtMillis = currentTimeMillis(), attemptId = newId(),
    )

    private fun Attempt.toRecording(samples: FloatArray) = VoiceRecording(
        attemptId = requireNotNull(attemptId) { "toAttempt always sets the id" },
        glyph = glyph, mode = mode, result = result, samples = samples,
    )

    private companion object {
        val NOTHING_HEARD = PronunciationResult(0f, false, null, "", nothingHeard = true)
    }
}

/** Store the best scores for the letter and decide mastery (50% pronunciation + 50% handwriting ≥ 80). */
class SaveLetterResultUseCase(private val progress: ProgressRepository) {
    suspend operator fun invoke(glyph: String, pronunciation: Int?, handwriting: Int?, needsReview: Boolean) {
        val current = progress.observe(glyph).first()
        val p = maxOf(current.pronunciationScore ?: 0, pronunciation ?: 0).takeIf { it > 0 }
        val h = maxOf(current.handwritingScore ?: 0, handwriting ?: 0).takeIf { it > 0 }
        val updated = current.copy(
            pronunciationScore = p, handwritingScore = h, attempts = current.attempts + 1,
            needsReview = needsReview,
        )
        progress.updateProgress(updated.copy(mastered = (updated.overall ?: 0) >= AppConfig.UNLOCK_THRESHOLD))
    }
}

class ObserveLetterProgressUseCase(private val progress: ProgressRepository) {
    operator fun invoke(glyph: String): Flow<LetterProgress> = progress.observe(glyph)
}
