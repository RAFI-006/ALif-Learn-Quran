package com.alif.app.core.data.content

import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ManifestItemDoc
import com.alif.app.core.data.remote.model.ResponsesDoc
import com.alif.app.core.data.repository.ConfigRepositoryImpl
import com.alif.app.core.data.repository.ManifestRepositoryImpl
import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.InstalledFile
import com.alif.app.testing.FakeContentDao
import com.alif.app.testing.FakeContentRemote
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FirestoreContentSyncTest {
    private val remote = FakeContentRemote()
    private val dao = FakeContentDao()
    private val manifests = ManifestRepositoryImpl(dao)
    private val sync = FirestoreContentSync(remote, dao, manifests, Clock { 42 })

    private fun scorer(version: String, url: String, sha: String = "REPLACE") =
        ManifestDoc(manifestVersion = 1, scorer = ManifestItemDoc(version = version, url = url, sha256 = sha))

    @Test fun configFromTheServerReplacesTheDefaults() = runTest {
        val config = ConfigRepositoryImpl(dao)
        assertEquals(80, config.current().passMark)
        remote.config = AppConfigDoc(passMark = 85, maxTriesBeforeContinue = 4)
        assertIs<AppResult.Success<Unit>>(sync.refresh())
        assertEquals(85, config.current().passMark)
        assertEquals(4, config.current().maxTriesBeforeContinue)
    }

    @Test fun serverManifestWinsButWhatIsInstalledOnThePhoneIsKept() = runTest {
        remote.manifest = scorer("alif-letter-1.1-family", url = "https://example.com/scorer.json")
        sync.refresh()
        manifests.saveInstalled(listOf(InstalledFile(ContentItem.SCORER, "alif-letter-1.1-family", "/models/1.1/scorer.json")))

        remote.manifest = scorer("alif-letter-1.2-family", url = "https://example.com/scorer-2.json")
        sync.refresh()
        assertEquals("alif-letter-1.2-family", manifests.current()?.scorer?.version)
        assertEquals("https://example.com/scorer-2.json", manifests.current()?.scorer?.url)
        assertEquals(InstalledFile(ContentItem.SCORER, "alif-letter-1.1-family", "/models/1.1/scorer.json"), manifests.installed(ContentItem.SCORER))
    }

    @Test fun forgettingAFileClearsOnlyThatFile() = runTest {
        remote.manifest = scorer("alif-letter-1.1-family", url = "https://example.com/scorer.json")
        sync.refresh()
        manifests.saveInstalled(
            listOf(
                InstalledFile(ContentItem.SCORER, "alif-letter-1.1-family", "/models/s/scorer.json"),
                InstalledFile(ContentItem.MODEL, "alif-phoneme-1.1.0", "/models/m/model.onnx"),
            ),
        )
        manifests.forget(ContentItem.MODEL)
        assertNull(manifests.installed(ContentItem.MODEL))
        assertEquals("/models/s/scorer.json", manifests.installed(ContentItem.SCORER)?.path)
    }

    @Test fun placeholderDetection() {
        assertTrue(isPlaceholder("REPLACE_WITH_HUGGING_FACE_URL"))
        assertTrue(isPlaceholder(""))
        assertTrue(isPlaceholder(null))
        assertEquals("https://x", "https://x".realValueOrNull())
    }

    @Test fun realValueIsTrimmed() {
        assertEquals("https://x", " https://x\n".realValueOrNull())
        assertTrue(isPlaceholder(" REPLACE_WITH_SHA256"))
        assertNull("   ".realValueOrNull())
    }

    @Test fun newerTeacherLinesReplaceTheOldOnesAndAreFetchedOnlyOnce() = runTest {
        dao.upsertLines(listOf(ResponseLineEntity("en", "pass_old", "old", version = 1)))
        remote.responses["en"] = ResponsesDoc(version = 2, lines = mapOf("pass_1" to "[warmly] Beautiful."))
        remote.manifest = ManifestDoc(manifestVersion = 1, responses = mapOf("en" to 2))
        sync.refresh()
        assertEquals(listOf("pass_1"), dao.lines("en").map { it.key })
        assertEquals(2, dao.linesVersion("en"))

        remote.responses["en"] = ResponsesDoc(version = 2, lines = mapOf("pass_2" to "changed without a version bump"))
        sync.refresh()
        assertEquals(listOf("pass_1"), dao.lines("en").map { it.key })
    }
}
