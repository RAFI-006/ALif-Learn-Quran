package com.alif.app.core.domain.model

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VoicePlaylistTest {
    private val keys = setOf(
        "pass_1", "pass_2", "close_1", "nothing_1", "fail_try_1", "move_on_1",
        "intro_baa", "say_baa", "tip_baa", "like_baa", "like_qaaf",
    )

    private fun keysFor(speech: Speech) = VoicePlaylist.keysFor(speech, keys, Random(SEED))

    @Test fun passPicksOneOfThePassVariants() {
        val playlist = keysFor(Speech.Pass)
        assertEquals(1, playlist.size)
        assertTrue(playlist.single() in setOf("pass_1", "pass_2"))
    }

    @Test fun closeAddsTheTipForTheTargetLetter() =
        assertEquals(listOf("close_1", "tip_baa"), keysFor(Speech.Close(BAA)))

    @Test fun failWithTriesLeftSaysWhatItSoundedLikeThenTipThenTryAgain() =
        assertEquals(listOf("like_qaaf", "tip_baa", "fail_try_1"), keysFor(Speech.Fail(BAA, QAAF, isLastTry = false)))

    @Test fun failOnTheLastTryMovesOn() =
        assertEquals(listOf("like_qaaf", "move_on_1"), keysFor(Speech.Fail(BAA, QAAF, isLastTry = true)))

    @Test fun failWithoutANamedLetterSkipsTheSoundedLikeLine() =
        assertEquals(listOf("tip_baa", "fail_try_1"), keysFor(Speech.Fail(BAA, heardGlyph = null, isLastTry = false)))

    @Test fun nothingHeardAsksAgain() = assertEquals(listOf("nothing_1"), keysFor(Speech.NothingHeard))

    @Test fun lessonStartIntroducesThenPrompts() =
        assertEquals(listOf("intro_baa", "say_baa"), keysFor(Speech.Introduce(BAA)))

    @Test fun keysTheLanguageDoesNotHaveAreSkipped() =
        assertEquals(emptyList(), VoicePlaylist.keysFor(Speech.Close("ت"), setOf("tip_baa"), Random(SEED)))

    @Test fun captionDropsAudioTags() =
        assertEquals("Hmm, that sounded like Baa.", VoiceLine("like_baa", "[thoughtfully]  Hmm, that sounded like Baa.", null).caption)

    private companion object {
        const val SEED = 7
        const val BAA = "ب"
        const val QAAF = "ق"
    }
}
