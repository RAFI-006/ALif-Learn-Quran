package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.domain.model.AddressAs
import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.VoiceSpeed
import kotlin.test.Test
import kotlin.test.assertEquals

class ProfileMappersTest {
    @Test fun entityToDocToEntityKeepsEveryField() {
        val back = TestRows.profile.toDoc().toEntity(now = TestRows.NOW)
        assertEquals(TestRows.profile, back)
    }

    @Test fun docCarriesUpdatedAtFromTheSyncColumns() {
        assertEquals(TestRows.profile.sync.updatedAt, TestRows.profile.toDoc().updatedAt.toMillisOrNull())
    }

    @Test fun downloadedProfileIsAlreadySynced() {
        val back = TestRows.profile.copy(sync = TestRows.profile.sync.touched(TestRows.NOW)).toDoc().toEntity(TestRows.NOW)
        assertEquals(SyncState.SYNCED, back.sync.syncState)
        assertEquals(TestRows.NOW, back.sync.syncedAt)
    }

    @Test fun domainUsesSchemaIds() {
        val profile = TestRows.profile.toDomain()
        assertEquals(AddressAs.MALE, profile.addressAs)
        assertEquals(AgeGroup.AGE_25_TO_39, profile.ageGroup)
        assertEquals(Teacher.KHURRAM, profile.teacher)
        assertEquals(VoiceSpeed.SLOW, profile.voiceSpeed)
        assertEquals(true, profile.onboarded)
    }

    @Test fun unknownTeacherFallsBackToTheDefault() =
        assertEquals(Teacher.Default, TestRows.profile.copy(teacherId = "someone_new").toDomain().teacher)
}
