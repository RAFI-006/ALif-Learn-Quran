package com.alif.app.ml

import com.alif.app.ml.model.ModelMeta
import com.alif.app.ml.model.ScorerConfig
import com.alif.app.ml.scoring.LetterScorer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Small synthetic tests for the scoring rules. Next step: a parity test that feeds real model
 * outputs and compares with ml/testdata/letter_scorer.csv (exported by the notebook).
 */
class LetterScorerTest {
    private val vocab = listOf("<pad>", "q", "k", "s", "S", "b", "m", "aa", "a", "f", "<", "n")
    private val meta = ModelMeta(vocab = vocab, blank = 0, modelVersion = "test")
    private val cfg = ScorerConfig(
        scorer = "alif-letter-1.1-family",
        families = listOf(listOf("ا", "ع", "ح", "ه"), listOf("خ", "غ", "ق", "ك"), listOf("س", "ص"), listOf("ب", "م", "ف", "و")),
        tokenToLetter = mapOf("q" to "ق", "k" to "ك", "s" to "س", "S" to "ص", "b" to "ب", "m" to "م", "f" to "ف", "<" to "ا", "n" to "ن"),
        vowels = listOf("a", "aa", "i", "ii", "u", "uu"),
        firstSoundTokens = mapOf("ق" to listOf("q"), "ك" to listOf("k"), "س" to listOf("s"), "ص" to listOf("S"),
            "ب" to listOf("b"), "م" to listOf("m"), "ف" to listOf("f"), "ا" to listOf("<"), "ن" to listOf("n")),
    )
    private val scorer = LetterScorer(meta, cfg)

    /** Builds [frames][vocab] probs where each token in `seq` is the argmax for 3 frames. */
    private fun clip(vararg seq: String): Array<FloatArray> = seq.flatMap { tok ->
        List(3) { FloatArray(vocab.size) { 0.01f }.also { it[vocab.indexOf(tok)] = 0.9f } }
    }.toTypedArray()

    @Test fun exactLetterScoresAbove90() {
        val r = scorer.score("ق", clip("q", "aa", "f"))
        assertTrue(r.passed); assertTrue(r.score >= 90f); assertNull(r.soundedLike)
    }

    @Test fun sameFamilyPassesInThe80s() {
        val r = scorer.score("ق", clip("k", "aa", "f"))
        assertTrue(r.passed); assertTrue(r.score in 80f..89.9f); assertEquals("ك", r.soundedLike)
    }

    @Test fun otherFamilyFails() {
        val r = scorer.score("س", clip("b", "aa"))
        assertFalse(r.passed); assertEquals("ب", r.soundedLike)
    }

    @Test fun vowelOnlyMeansNothingHeard() {
        val r = scorer.score("ب", clip("aa"))
        assertTrue(r.nothingHeard); assertEquals(0f, r.score)
    }
}
