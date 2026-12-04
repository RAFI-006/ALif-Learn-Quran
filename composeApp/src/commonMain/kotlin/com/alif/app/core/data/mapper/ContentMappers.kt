package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.entity.AppConfigEntity
import com.alif.app.core.data.local.db.entity.AvatarColumns
import com.alif.app.core.data.local.db.entity.ContentManifestEntity
import com.alif.app.core.data.local.db.entity.ManifestItemColumns
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity
import com.alif.app.core.data.local.db.entity.withLocalFrom
import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.remote.model.AvatarDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ManifestItemDoc
import com.alif.app.core.data.remote.model.ResponsesDoc
import com.alif.app.core.data.remote.model.VoiceLineDto
import com.alif.app.core.domain.model.AvatarManifest
import com.alif.app.core.domain.model.ContentManifest
import com.alif.app.core.domain.model.ManifestItem
import com.alif.app.core.domain.model.ServerConfig
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.domain.model.VoiceCacheEntry

fun AppConfigDoc.toEntity(fetchedAt: Long) = AppConfigEntity(
    unlockThreshold = unlockThreshold, minSkillScore = minSkillScore, pronunciationWeight = pronunciationWeight,
    handwritingWeight = handwritingWeight, maxTriesBeforeContinue = maxTriesBeforeContinue,
    nothingHeardCountsAsTry = nothingHeardCountsAsTry, passMark = passMark, recordingMaxMs = recordingMaxMs,
    minSupportedAppVersion = minSupportedAppVersion, maintenanceMode = maintenanceMode,
    maintenanceMessage = maintenanceMessage, featureFlags = featureFlags, updatedAt = updatedAt.toMillisOrNull(),
    fetchedAt = fetchedAt,
)

fun AppConfigEntity.toDomain() = ServerConfig(
    unlockThreshold = unlockThreshold, minSkillScore = minSkillScore, pronunciationWeight = pronunciationWeight,
    handwritingWeight = handwritingWeight, maxTriesBeforeContinue = maxTriesBeforeContinue,
    nothingHeardCountsAsTry = nothingHeardCountsAsTry, passMark = passMark, recordingMaxMs = recordingMaxMs,
    minSupportedAppVersion = minSupportedAppVersion, maintenanceMode = maintenanceMode,
    maintenanceMessage = maintenanceMessage, featureFlags = featureFlags, updatedAtMillis = updatedAt,
)

/** Server wins for the manifest, but what is installed on this phone (`local*`) is kept from [previous]. */
fun ManifestDoc.toEntity(fetchedAt: Long, previous: ContentManifestEntity?) = ContentManifestEntity(
    manifestVersion = manifestVersion, model = model?.toColumns(), modelMeta = modelMeta?.toColumns(),
    scorer = scorer?.toColumns(), avatars = avatars.mapValues { it.value.toColumns() }, responseVersions = responses,
    updatedAt = updatedAt.toMillisOrNull(), fetchedAt = fetchedAt,
).withLocalFrom(previous)

fun ContentManifestEntity.toDomain() = ContentManifest(
    manifestVersion = manifestVersion, model = model?.toDomain(), modelMeta = modelMeta?.toDomain(),
    scorer = scorer?.toDomain(), avatars = avatars.mapValues { it.value.toDomain() },
    responseVersions = responseVersions, updatedAtMillis = updatedAt,
)

/** All lines of one language; each row keeps the doc's version so a newer doc replaces them. */
fun ResponsesDoc.toEntities(): List<ResponseLineEntity> =
    lines.map { (key, text) -> ResponseLineEntity(lang = lang, key = key, text = text, version = version) }

/** `null` for a teacher this app version doesn't know. */
fun VoiceCacheEntity.toDomainOrNull(): VoiceCacheEntry? = Teacher.fromId(teacherId)?.let { teacher ->
    VoiceCacheEntry(
        teacher = teacher, lang = lang, key = key, text = text, hash = hash, filePath = filePath, bytes = bytes,
        downloadedAtMillis = downloadedAt, lastPlayedAtMillis = lastPlayedAt,
    )
}

private fun ManifestItemDoc.toColumns() =
    ManifestItemColumns(version = version, url = url, sha256 = sha256, sizeBytes = sizeBytes, minAppVersion = minAppVersion)

private fun ManifestItemColumns.toDomain() =
    ManifestItem(version = version, url = url, sha256 = sha256, sizeBytes = sizeBytes, minAppVersion = minAppVersion)

private fun AvatarDoc.toColumns() = AvatarColumns(rigVersion, rigUrl, behaviorsVersion, behaviorsUrl)

private fun AvatarColumns.toDomain() = AvatarManifest(rigVersion, rigUrl, behaviorsVersion, behaviorsUrl)

/** The cache row for a line downloaded to [filePath]. */
fun VoiceLineDto.toCacheEntity(teacherId: String, lang: String, filePath: String, bytes: Long, downloadedAt: Long) =
    VoiceCacheEntity(
        teacherId = teacherId, lang = lang, key = key, text = text, hash = hash, filePath = filePath, bytes = bytes,
        downloadedAt = downloadedAt,
    )
