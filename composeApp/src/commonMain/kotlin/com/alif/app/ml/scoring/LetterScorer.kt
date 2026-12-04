package com.alif.app.ml.scoring

import com.alif.app.ml.model.ModelMeta
import com.alif.app.ml.model.ScorerConfig
import kotlin.math.min
import kotlin.math.roundToInt

data class PronunciationResult(
    val score: Float,            // 0–100
    val passed: Boolean,         // score >= pass (80)
    val soundedLike: String?,    // the letter it sounded like (null when exact)
    val heard: String,           // heard sound tokens, space separated
    val nothingHeard: Boolean,   // app rule: don't count as a try, ask again
)

/**
 * Kotlin port of ml/reference/alif_letter_scorer_reference.py (scorer alif-letter-1.1-family).
 * exact letter → 90–100 · same sound family → 80–89 (pass) · other family → < 80 (fail) · nothing heard → 0.
 * Keep this pure (no platform code) so it is unit-testable against ml/testdata/letter_scorer.csv.
 */
class LetterScorer(private val meta: ModelMeta, private val cfg: ScorerConfig) {
    private val vocabIndex = meta.vocab.withIndex().associate { (i, t) -> t to i }
    private val vowels = cfg.vowels.toSet()
    private val families = cfg.families.map { it.toSet() }
    private val special = setOf("<pad>", "<s>", "</s>", "<unk>", "<eos>", "sil", "|", "")

    fun score(target: String, probs: Array<FloatArray>): PronunciationResult {
        val heard = greedyDecode(probs)
        val heardText = heard.joinToString(" ")
        val h = firstLetterHeard(heard)
            ?: return PronunciationResult(0f, false, null, heardText, nothingHeard = true)

        val pt = conf(probs, target)
        val raw = when {
            h == target -> 90f + 10f * min(1f, pt)
            h in familyOf(target) -> 80f + 9f * share(pt, conf(probs, h))
            else -> 79f * share(pt, conf(probs, h))
        }
        val score = (raw * 10).roundToInt() / 10f
        return PronunciationResult(score, score >= cfg.pass, if (h == target) null else h, heardText, nothingHeard = false)
    }

    private fun greedyDecode(probs: Array<FloatArray>): List<String> {
        val out = mutableListOf<String>()
        var prev = -1
        for (frame in probs) {
            var best = 0
            for (i in frame.indices) if (frame[i] > frame[best]) best = i
            if (best != prev && best != meta.blank) {
                val tok = meta.vocab[best]
                if (tok !in special) out += tok
            }
            prev = best
        }
        return out
    }

    /** First consonant; a leading hamza "<" only counts if a vowel follows it. Doubled tokens (bb) count as b. */
    private fun firstLetterHeard(heard: List<String>): String? {
        heard.forEachIndexed { k, t ->
            if (t in vowels) return@forEachIndexed
            if (t == "<" && k + 1 < heard.size && heard[k + 1] !in vowels) return@forEachIndexed
            cfg.tokenToLetter[t]?.let { return it }
            if (t.length == 2 && t[0] == t[1]) cfg.tokenToLetter[t[0].toString()]?.let { return it }
        }
        return null
    }

    private fun familyOf(glyph: String): Set<String> =
        families.filter { glyph in it }.flatten().toSet().ifEmpty { setOf(glyph) }

    /** Max over frames of the summed probability of the letter's first-sound token(s). */
    private fun conf(probs: Array<FloatArray>, glyph: String): Float {
        val idx = cfg.firstSoundTokens[glyph].orEmpty().mapNotNull { vocabIndex[it] }
        if (idx.isEmpty()) return 0f
        var best = 0f
        for (frame in probs) {
            var s = 0f
            for (i in idx) s += frame[i]
            if (s > best) best = s
        }
        return best
    }

    private fun share(pt: Float, ph: Float): Float = pt / maxOf(pt + ph, 1e-9f)
}
