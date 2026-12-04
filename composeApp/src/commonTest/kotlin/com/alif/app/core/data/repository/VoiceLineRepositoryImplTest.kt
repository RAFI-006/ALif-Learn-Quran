package com.alif.app.core.data.repository

import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.data.content.VoiceFiles
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.core.domain.model.UserProfile
import com.alif.app.testing.FakeContentDao
import com.alif.app.testing.FakeDownloader
import com.alif.app.testing.FakeProfileRepository
import com.alif.app.testing.FakeVoiceCacheDao
import com.alif.app.testing.FakeVoiceRemote
import kotlinx.coroutines.test.runTest
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VoiceLineRepositoryImplTest {
    private val content = FakeContentDao()
    private val cache = FakeVoiceCacheDao()
    private val remote = FakeVoiceRemote(SERVER_LINES)
    private val downloader = FakeDownloader()
    private val profiles = FakeProfileRepository(UserProfile(teachingLanguage = TeachingLanguage.HINDI))
    private val files = VoiceFiles(Path(SystemTemporaryDirectory, "alif-voice-test-${Random.nextLong()}").toString())
    private val repo = VoiceLineRepositoryImpl(content, cache, remote, downloader, files, profiles, Clock { NOW })

    private suspend fun phoneHas(lines: Map<String, String>) =
        content.replaceLines(EN, lines.map { (key, text) -> ResponseLineEntity(EN, key, text, version = 2) })

    @Test fun missingLineIsFetchedOnceThenPlaysFromThePhone() = runTest {
        phoneHas(SERVER_LINES)
        val first = assertNotNull(repo.line(Teacher.NOOR, EN, PASS))
        val path = assertNotNull(first.filePath)
        assertTrue(SystemFileSystem.exists(Path(path)))
        assertEquals(listOf(PASS), remote.singleCalls)

        val again = assertNotNull(repo.line(Teacher.NOOR, EN, PASS))
        assertEquals(path, again.filePath)
        assertEquals(listOf(PASS), remote.singleCalls)
        assertEquals(NOW, cache.get(Teacher.NOOR.id, EN, PASS)?.lastPlayedAt)
    }

    @Test fun changedTextMakesTheCachedFileStale() = runTest {
        phoneHas(SERVER_LINES)
        val old = assertNotNull(repo.line(Teacher.NOOR, EN, PASS)?.filePath)

        val newText = "[warmly] Perfect."
        remote.lines = SERVER_LINES + (PASS to newText)
        phoneHas(SERVER_LINES + (PASS to newText))
        val line = assertNotNull(repo.line(Teacher.NOOR, EN, PASS))
        assertEquals(newText, line.text)
        assertEquals(2, remote.singleCalls.size)
        assertFalse(SystemFileSystem.exists(Path(old)))
    }

    @Test fun offlineAndNotCachedGivesTheCaptionWithoutSound() = runTest {
        phoneHas(SERVER_LINES)
        remote.offline = true
        val line = assertNotNull(repo.line(Teacher.NOOR, EN, PASS))
        assertNull(line.filePath)
        assertEquals("Beautiful, that's exactly right.", line.caption)
        assertNull(cache.get(Teacher.NOOR.id, EN, PASS))
    }

    @Test fun unknownKeyHasNoLine() = runTest {
        phoneHas(SERVER_LINES)
        assertNull(repo.line(Teacher.NOOR, EN, "pass_99"))
    }

    @Test fun languageWithoutLinesFallsBackToEnglish() = runTest {
        phoneHas(SERVER_LINES)
        assertEquals(EN, repo.resolveLanguage("hi"))
        assertEquals(SERVER_LINES.keys, repo.keys(EN))
    }

    @Test fun prefetchDownloadsOnlyWhatIsMissingAndRetriesFailuresNextTime() = runTest {
        phoneHas(SERVER_LINES)
        repo.line(Teacher.NOOR, EN, PASS)
        remote.failing = setOf(TIP)

        assertEquals(AppResult.Success(1), repo.prefetch())
        assertEquals(listOf(listOf(CLOSE, TIP)), remote.batchCalls)

        remote.failing = emptySet()
        assertEquals(AppResult.Success(1), repo.prefetch())
        assertEquals(listOf(TIP), remote.batchCalls.last())

        assertEquals(AppResult.Success(0), repo.prefetch())
        assertEquals(2, remote.batchCalls.size)
    }

    private companion object {
        const val NOW = 42L
        const val EN = "en"
        const val PASS = "pass_1"
        const val CLOSE = "close_1"
        const val TIP = "tip_baa"
        val SERVER_LINES = mapOf(
            PASS to "[warmly] Beautiful, that's exactly right.",
            CLOSE to "[encouragingly] Very close, that's a pass.",
            TIP to "[calmly] Press your lips together.",
        )
    }
}
