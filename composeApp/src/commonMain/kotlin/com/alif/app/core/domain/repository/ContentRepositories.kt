package com.alif.app.core.domain.repository

import com.alif.app.core.domain.model.ContentManifest
import com.alif.app.core.domain.model.ServerConfig
import kotlinx.coroutines.flow.Flow

/** `config/app` from Room (server always wins). Built-in defaults until the first fetch. */
interface ConfigRepository {
    fun observeConfig(): Flow<ServerConfig>
    suspend fun current(): ServerConfig
}

/** Downloadable files listed in `config/manifest` (schema §3.9). */
enum class ContentItem { MODEL, MODEL_META, SCORER }

/** A verified file on this phone: which manifest [version] it is and where it lives. */
data class InstalledFile(val item: ContentItem, val version: String, val path: String)

/** `config/manifest` from Room, plus which version of each file is installed on this phone. */
interface ManifestRepository {
    suspend fun current(): ContentManifest?
    suspend fun installed(item: ContentItem): InstalledFile?

    /** Records several files in ONE transaction, only after each was verified and moved into place. */
    suspend fun saveInstalled(files: List<InstalledFile>)

    /** Forgets an installed file (e.g. ONNX could not open it), so the next check downloads it again. */
    suspend fun forget(item: ContentItem)
}
