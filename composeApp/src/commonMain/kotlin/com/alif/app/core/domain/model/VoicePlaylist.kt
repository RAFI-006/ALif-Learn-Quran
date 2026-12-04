package com.alif.app.core.domain.model

import kotlin.random.Random

/**
 * Schema §3.6: which `responses/{lang}` keys play for a [Speech], in order. A group (`pass_*`) picks one
 * random variant among the keys this language has; a key the language doesn't have is skipped.
 */
object VoicePlaylist {
    private const val PASS = "pass_"
    private const val CLOSE = "close_"
    private const val NOTHING = "nothing_"
    private const val FAIL_TRY = "fail_try_"
    private const val MOVE_ON = "move_on_"
    private const val INTRO = "intro_"
    private const val SAY = "say_"
    private const val LIKE = "like_"
    private const val TIP = "tip_"

    fun keysFor(speech: Speech, available: Set<String>, random: Random = Random.Default): List<String> =
        slotsFor(speech).mapNotNull { it.pick(available, random) }

    private fun slotsFor(speech: Speech): List<Slot> = when (speech) {
        is Speech.Introduce -> listOf(letter(INTRO, speech.glyph), letter(SAY, speech.glyph))
        is Speech.Prompt -> listOf(letter(SAY, speech.glyph))
        Speech.Pass -> listOf(Slot.Group(PASS))
        is Speech.Close -> listOf(Slot.Group(CLOSE), letter(TIP, speech.glyph))
        is Speech.Fail -> failSlots(speech)
        Speech.NothingHeard -> listOf(Slot.Group(NOTHING))
    }

    private fun failSlots(fail: Speech.Fail): List<Slot> {
        val heard = letter(LIKE, fail.heardGlyph)
        return if (fail.isLastTry) listOf(heard, Slot.Group(MOVE_ON))
        else listOf(heard, letter(TIP, fail.glyph), Slot.Group(FAIL_TRY))
    }

    private fun letter(prefix: String, glyph: String?): Slot =
        LetterIds.idOrNull(glyph)?.let { Slot.Exact(prefix + it) } ?: Slot.None

    private sealed interface Slot {
        fun pick(available: Set<String>, random: Random): String?

        data class Exact(val key: String) : Slot {
            override fun pick(available: Set<String>, random: Random) = key.takeIf { it in available }
        }

        data class Group(val prefix: String) : Slot {
            override fun pick(available: Set<String>, random: Random) =
                available.filter { it.startsWith(prefix) }.sorted().randomOrNull(random)
        }

        data object None : Slot {
            override fun pick(available: Set<String>, random: Random): String? = null
        }
    }
}
