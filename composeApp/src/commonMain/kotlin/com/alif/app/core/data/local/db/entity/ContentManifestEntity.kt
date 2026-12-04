package com.alif.app.core.data.local.db.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * `config/manifest` (schema §3.9), one row, plus what is installed on this phone (`local*`): the
 * version and file path of each ML file. A file counts as installed only after its checksum passed.
 */
@Entity(tableName = "content_manifest")
data class ContentManifestEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val manifestVersion: Int,
    @Embedded(prefix = "model_") val model: ManifestItemColumns? = null,
    @Embedded(prefix = "modelMeta_") val modelMeta: ManifestItemColumns? = null,
    @Embedded(prefix = "scorer_") val scorer: ManifestItemColumns? = null,
    val avatars: Map<String, AvatarColumns> = emptyMap(),
    val responseVersions: Map<String, Int> = emptyMap(),
    val updatedAt: Long? = null,
    val fetchedAt: Long,
    val localModelVersion: String? = null,
    val localModelMetaVersion: String? = null,
    val localScorerVersion: String? = null,
    val localModelPath: String? = null,
    val localModelMetaPath: String? = null,
    val localScorerPath: String? = null,
    val localAvatarVersions: Map<String, Int> = emptyMap(),
    val localResponseVersions: Map<String, Int> = emptyMap(),
) {
    companion object { const val SINGLE_ROW_ID = 1 }
}

/** Server wins for the manifest; what is installed on this phone is kept from [previous]. */
fun ContentManifestEntity.withLocalFrom(previous: ContentManifestEntity?): ContentManifestEntity = copy(
    localModelVersion = previous?.localModelVersion, localModelMetaVersion = previous?.localModelMetaVersion,
    localScorerVersion = previous?.localScorerVersion, localModelPath = previous?.localModelPath,
    localModelMetaPath = previous?.localModelMetaPath, localScorerPath = previous?.localScorerPath,
    localAvatarVersions = previous?.localAvatarVersions.orEmpty(),
    localResponseVersions = previous?.localResponseVersions.orEmpty(),
)

data class ManifestItemColumns(
    val version: String,
    val url: String? = null,
    val sha256: String? = null,
    val sizeBytes: Long? = null,
    val minAppVersion: String? = null,
)

@Serializable
data class AvatarColumns(
    val rigVersion: Int = 1,
    val rigUrl: String? = null,
    val behaviorsVersion: Int = 1,
    val behaviorsUrl: String? = null,
)

/** One ML file's installed columns; both `null` = not installed. */
data class InstalledColumns(val version: String?, val path: String?)

/** New installed columns per ML file; a file left `null` keeps what the row already has. */
data class InstalledChange(
    val model: InstalledColumns? = null,
    val modelMeta: InstalledColumns? = null,
    val scorer: InstalledColumns? = null,
) {
    fun applyTo(row: ContentManifestEntity): ContentManifestEntity = row
        .let { r -> model?.let { r.copy(localModelVersion = it.version, localModelPath = it.path) } ?: r }
        .let { r -> modelMeta?.let { r.copy(localModelMetaVersion = it.version, localModelMetaPath = it.path) } ?: r }
        .let { r -> scorer?.let { r.copy(localScorerVersion = it.version, localScorerPath = it.path) } ?: r }
}
