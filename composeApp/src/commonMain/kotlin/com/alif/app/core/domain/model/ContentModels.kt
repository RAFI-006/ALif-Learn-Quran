package com.alif.app.core.domain.model

/** `config/app` (schema §3.8): rules the server may tune. Server always wins. */
data class ServerConfig(
    val unlockThreshold: Int,
    val minSkillScore: Int,
    val pronunciationWeight: Double,
    val handwritingWeight: Double,
    val maxTriesBeforeContinue: Int,
    val nothingHeardCountsAsTry: Boolean,
    val passMark: Int,
    val recordingMaxMs: Long,
    val minSupportedAppVersion: String?,
    val maintenanceMode: Boolean,
    val maintenanceMessage: String?,
    val featureFlags: Map<String, Boolean>,
    val updatedAtMillis: Long?,
) {
    /** Beta voice collection: only `alif-dev` sets this flag. Missing = off, so production never uploads audio. */
    val uploadsRecordings: Boolean get() = featureFlags[UPLOAD_VOICE_RECORDINGS_FLAG] == true

    private companion object {
        const val UPLOAD_VOICE_RECORDINGS_FLAG = "uploadVoiceRecordings"
    }
}

/** One downloadable file in the manifest. `url == null` = use the copy bundled in the app. */
data class ManifestItem(
    val version: String,
    val url: String?,
    val sha256: String?,
    val sizeBytes: Long?,
    val minAppVersion: String?,
)

data class AvatarManifest(
    val rigVersion: Int,
    val rigUrl: String?,
    val behaviorsVersion: Int,
    val behaviorsUrl: String?,
)

/** `config/manifest` (schema §3.9): the latest downloadable content. */
data class ContentManifest(
    val manifestVersion: Int,
    val model: ManifestItem?,
    val modelMeta: ManifestItem?,
    val scorer: ManifestItem?,
    val avatars: Map<String, AvatarManifest>,
    val responseVersions: Map<String, Int>,
    val updatedAtMillis: Long?,
)

/** A teacher line saved on the phone (local `voice_cache` index, schema §4). */
data class VoiceCacheEntry(
    val teacher: Teacher,
    val lang: String,
    val key: String,
    val text: String,
    val hash: String,
    val filePath: String,
    val bytes: Long,
    val downloadedAtMillis: Long,
    val lastPlayedAtMillis: Long?,
)
