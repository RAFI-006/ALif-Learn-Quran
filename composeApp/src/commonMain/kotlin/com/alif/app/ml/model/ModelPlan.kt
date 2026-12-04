package com.alif.app.ml.model

import com.alif.app.core.domain.repository.ContentItem

/** One file to fetch: everything from its `config/manifest` entry. */
data class ModelFile(
    val item: ContentItem,
    val fileName: String,
    val version: String,
    val url: String,
    val sha256: String,
    val sizeBytes: Long,
)

/** Where each of the three files comes from right now. */
sealed interface FileSource {
    /** Downloaded, verified, version matches the manifest, size matches. */
    data class Installed(val path: String) : FileSource

    /** Debug switch: no model URL, so the model copied onto the phone by hand is used. */
    data class OnDevice(val path: String) : FileSource

    /** Meta / scorer without a URL: the copy shipped inside the app. */
    data object Bundled : FileSource
    data class Download(val file: ModelFile) : FileSource

    /** No model URL and no model on the phone. */
    data object Missing : FileSource
}

data class ModelPlan(val sources: Map<ContentItem, FileSource>, val hasManifest: Boolean) {
    /** Download order: the two small JSON files first, then the big model. */
    val downloads: List<ModelFile> = DOWNLOAD_ORDER.mapNotNull { (sources[it] as? FileSource.Download)?.file }
    val bytesNeeded: Long = downloads.sumOf { it.sizeBytes }
    val isModelMissing: Boolean = sources[ContentItem.MODEL] == FileSource.Missing

    /** Ready only when nothing needs downloading and the model file is there. */
    fun readyOrNull(): ModelState.Ready? {
        if (downloads.isNotEmpty()) return null
        val model = pathOf(ContentItem.MODEL) ?: return null
        return ModelState.Ready(model, pathOf(ContentItem.MODEL_META), pathOf(ContentItem.SCORER))
    }

    private fun pathOf(item: ContentItem): String? = when (val source = sources[item]) {
        is FileSource.Installed -> source.path
        is FileSource.OnDevice -> source.path
        FileSource.Bundled, is FileSource.Download, FileSource.Missing, null -> null
    }

    companion object {
        val DOWNLOAD_ORDER = listOf(ContentItem.MODEL_META, ContentItem.SCORER, ContentItem.MODEL)
    }
}
