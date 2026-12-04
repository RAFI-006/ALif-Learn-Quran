package com.alif.app.core.data.mapper

import com.alif.app.core.data.remote.model.AvatarDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ManifestItemDoc
import com.alif.app.core.data.remote.model.ResponsesDoc
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContentMappersTest {
    private val doc = ManifestDoc(
        manifestVersion = 2,
        model = ManifestItemDoc(version = "alif-phoneme-1.2.0", url = "REPLACE", sha256 = "REPLACE", sizeBytes = 313_000_000),
        avatars = mapOf("noor" to AvatarDoc(rigVersion = 2)),
        responses = mapOf("en" to 3),
    )

    @Test fun newManifestKeepsTheVersionsInstalledOnThePhone() {
        val old = doc.copy(manifestVersion = 1).toEntity(fetchedAt = 1, previous = null)
            .copy(localModelVersion = "alif-phoneme-1.1.0", localResponseVersions = mapOf("en" to 2))
        val fresh = doc.toEntity(fetchedAt = 2, previous = old)
        assertEquals(2, fresh.manifestVersion)
        assertEquals("alif-phoneme-1.2.0", fresh.model?.version)
        assertEquals("alif-phoneme-1.1.0", fresh.localModelVersion)
        assertEquals(mapOf("en" to 2), fresh.localResponseVersions)
    }

    @Test fun manifestToDomain() {
        val manifest = doc.toEntity(fetchedAt = 1, previous = null).toDomain()
        assertEquals(313_000_000, manifest.model?.sizeBytes)
        assertEquals(2, manifest.avatars.getValue("noor").rigVersion)
        assertNull(manifest.scorer)
        assertEquals(mapOf("en" to 3), manifest.responseVersions)
    }

    @Test fun responsesBecomeOneRowPerLineWithTheDocVersion() {
        val rows = ResponsesDoc(version = 2, lang = "en", lines = mapOf("pass_1" to "[warmly] Beautiful.", "tip_baa" to "Lips.")).toEntities()
        assertEquals(setOf("pass_1", "tip_baa"), rows.map { it.key }.toSet())
        assertEquals(listOf(2, 2), rows.map { it.version })
        assertEquals("[warmly] Beautiful.", rows.first { it.key == "pass_1" }.text)
    }

    @Test fun voiceCacheForAnUnknownTeacherIsSkipped() {
        val row = VoiceCacheEntity("noor", "en", "pass_1", "t", "h", "/f.mp3", 10, downloadedAt = 1)
        assertEquals(Teacher.NOOR, row.toDomainOrNull()?.teacher)
        assertNull(row.copy(teacherId = "amal").toDomainOrNull())
    }
}
