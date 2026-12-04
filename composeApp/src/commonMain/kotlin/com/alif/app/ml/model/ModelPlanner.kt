package com.alif.app.ml.model

import com.alif.app.core.data.content.ModelFiles
import com.alif.app.core.data.content.realValueOrNull
import com.alif.app.core.domain.model.ContentManifest
import com.alif.app.core.domain.model.ManifestItem
import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.InstalledFile
import com.alif.app.core.domain.repository.ManifestRepository
import okio.FileSystem
import okio.Path.Companion.toPath

/**
 * The ready check: compares `config/manifest` with what is installed. A file is ready when the installed
 * version equals the manifest version, the file exists and its size matches. An entry without a real URL,
 * sha256 and size is "not hosted": the model then comes from [localModel] (debug switch), meta and scorer
 * from the app bundle.
 */
class ModelPlanner(
    private val manifests: ManifestRepository,
    private val fs: FileSystem,
    private val localModel: ModelFiles,
) {
    suspend fun plan(): ModelPlan {
        val manifest = manifests.current()
        val sources = ContentItem.entries.associateWith { source(it, manifest?.entryFor(it)) }
        return ModelPlan(sources, hasManifest = manifest != null)
    }

    private suspend fun source(item: ContentItem, entry: ManifestItem?): FileSource {
        val file = entry?.toHostedFile(item) ?: return notHosted(item)
        val installed = manifests.installed(item)
        return if (installed != null && isReady(installed, file)) FileSource.Installed(installed.path) else FileSource.Download(file)
    }

    private fun isReady(installed: InstalledFile, file: ModelFile): Boolean =
        installed.version == file.version && fs.metadataOrNull(installed.path.toPath())?.size == file.sizeBytes

    private fun notHosted(item: ContentItem): FileSource = when (item) {
        ContentItem.MODEL -> localModel.model.toString().let { if (fs.exists(it.toPath())) FileSource.OnDevice(it) else FileSource.Missing }
        ContentItem.MODEL_META, ContentItem.SCORER -> FileSource.Bundled
    }
}

private fun ContentManifest.entryFor(item: ContentItem): ManifestItem? = when (item) {
    ContentItem.MODEL -> model
    ContentItem.MODEL_META -> modelMeta
    ContentItem.SCORER -> scorer
}

private fun ManifestItem.toHostedFile(item: ContentItem): ModelFile? {
    val link = url.realValueOrNull() ?: return null
    val hash = sha256.realValueOrNull() ?: return null
    val size = sizeBytes?.takeIf { it > 0 } ?: return null
    return ModelFile(item, item.fileName, version, link, hash, size)
}

val ContentItem.fileName: String
    get() = when (this) {
        ContentItem.MODEL -> ModelFiles.MODEL
        ContentItem.MODEL_META -> ModelFiles.MODEL_META
        ContentItem.SCORER -> ModelFiles.SCORER
    }
