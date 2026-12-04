package com.alif.app.ml

import com.alif.app.core.common.AppConfig
import com.alif.app.ml.audio.AudioPreprocessor
import com.alif.app.ml.model.ModelRepository
import com.alif.app.ml.model.ModelSessionProvider
import com.alif.app.ml.model.ModelState
import com.alif.app.ml.model.PhonemeModel
import com.alif.app.ml.scoring.LetterScorer
import com.alif.app.ml.scoring.PronunciationResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Scoring was asked for before the model was downloaded and verified. */
class ModelNotReadyException : IllegalStateException("Noor's listening model is not ready yet")

/**
 * Facade over the ML pieces once the model is Ready: shared ONNX session → prepare audio → infer → score.
 * Downloading is [ModelRepository]'s job; features only talk to this class, never to ONNX directly.
 */
class PronunciationEngine(
    private val models: ModelRepository,
    private val sessions: ModelSessionProvider,
) {
    private val lock = Mutex()
    private var scorer: LetterScorer? = null
    private var scorerFor: ModelState.Ready? = null

    var maxTries: Int = AppConfig.DEFAULT_MAX_TRIES
        private set

    /** Opens the ONNX session and the scorer for the Ready model. Throws while it isn't Ready. */
    suspend fun ensureReady() {
        prepare()
    }

    suspend fun score(targetGlyph: String, rawSamples: FloatArray): PronunciationResult {
        val (model, letterScorer) = prepare()
        val wav = AudioPreprocessor.prepare(rawSamples)
        return letterScorer.score(targetGlyph, model.infer(wav))
    }

    private suspend fun prepare(): Pair<PhonemeModel, LetterScorer> = lock.withLock {
        val ready = models.state.value as? ModelState.Ready ?: throw ModelNotReadyException()
        val model = openOrDiscard(ready.modelPath)
        model to (scorer.takeIf { scorerFor == ready } ?: loadScorer(ready))
    }

    /** A file ONNX can't open is forgotten, so the next check downloads it again. */
    private suspend fun openOrDiscard(modelPath: String): PhonemeModel = try {
        sessions.session(modelPath)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        models.discardModel()
        throw e
    }

    private suspend fun loadScorer(ready: ModelState.Ready): LetterScorer {
        val config = models.loadScorerConfig(ready)
        maxTries = config.maxTriesBeforeContinue
        return LetterScorer(models.loadMeta(ready), config).also {
            scorer = it
            scorerFor = ready
        }
    }
}
