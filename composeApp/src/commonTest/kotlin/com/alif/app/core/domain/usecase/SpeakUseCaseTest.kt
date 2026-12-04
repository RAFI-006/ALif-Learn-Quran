package com.alif.app.core.domain.usecase

import com.alif.app.core.domain.model.Speech
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.core.domain.model.VoiceSpeed
import com.alif.app.testing.FakeAudioPlayer
import com.alif.app.testing.FakeProfileRepository
import com.alif.app.testing.FakeVoiceLineRepository
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SpeakUseCaseTest {
    private val player = FakeAudioPlayer()
    private val lines = mapOf("intro_baa" to "[warmly] This is Baa.", "say_baa" to "[warmly] Now you say it: Baa.")

    private fun speak(repo: FakeVoiceLineRepository = FakeVoiceLineRepository(lines), speed: VoiceSpeed = VoiceSpeed.NORMAL) =
        SpeakUseCase(repo, player, FakeProfileRepository(UserProfile(voiceSpeed = speed)), Random(1))

    @Test fun playsThePlaylistInOrderWithCaptions() = runTest {
        val captions = mutableListOf<String>()
        val spoke = speak()(Speech.Introduce("ب")) { captions += it.caption }
        assertTrue(spoke)
        assertEquals(listOf("This is Baa.", "Now you say it: Baa."), captions)
        assertEquals(listOf("/voice/intro_baa.mp3" to 1f, "/voice/say_baa.mp3" to 1f), player.played)
    }

    @Test fun slowSpeedIsPassedToThePlayer() = runTest {
        speak(speed = VoiceSpeed.SLOW)(Speech.Prompt("ب")) {}
        assertEquals(listOf("/voice/say_baa.mp3" to VoiceSpeed.SLOW.rate), player.played)
    }

    @Test fun lineWithoutAudioShowsItsCaptionForAReadingPause() = runTest {
        val captions = mutableListOf<String>()
        speak(FakeVoiceLineRepository(lines, captionOnly = setOf("say_baa")))(Speech.Prompt("ب")) { captions += it.caption }
        assertEquals(listOf("Now you say it: Baa."), captions)
        assertTrue(player.played.isEmpty())
        assertTrue(currentTime > 0)
    }

    @Test fun aFileThatWontPlayFallsBackToTheCaption() = runTest {
        player.fails = true
        val spoke = speak()(Speech.Introduce("ب")) {}
        assertTrue(spoke)
        assertEquals(2, player.played.size)
    }

    @Test fun noLinesOnThePhoneMeansNothingToSay() = runTest {
        assertFalse(speak(FakeVoiceLineRepository())(Speech.Pass) {})
    }
}
