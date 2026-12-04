package com.alif.app.core.data.repository

import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.local.db.entity.ContentManifestEntity
import com.alif.app.core.data.local.db.entity.InstalledChange
import com.alif.app.core.data.local.db.entity.InstalledColumns
import com.alif.app.core.data.mapper.toDomain
import com.alif.app.core.domain.model.ContentManifest
import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.InstalledFile
import com.alif.app.core.domain.repository.ManifestRepository

class ManifestRepositoryImpl(private val dao: ContentDao) : ManifestRepository {

    override suspend fun current(): ContentManifest? = dao.getManifest()?.toDomain()

    override suspend fun installed(item: ContentItem): InstalledFile? = dao.getManifest()?.installed(item)

    override suspend fun saveInstalled(files: List<InstalledFile>) =
        dao.updateInstalled(files.fold(InstalledChange()) { change, file -> change.with(file.item, InstalledColumns(file.version, file.path)) })

    override suspend fun forget(item: ContentItem) = dao.updateInstalled(InstalledChange().with(item, InstalledColumns(null, null)))
}

private fun ContentManifestEntity.installed(item: ContentItem): InstalledFile? {
    val (version, path) = when (item) {
        ContentItem.MODEL -> localModelVersion to localModelPath
        ContentItem.MODEL_META -> localModelMetaVersion to localModelMetaPath
        ContentItem.SCORER -> localScorerVersion to localScorerPath
    }
    return if (version != null && path != null) InstalledFile(item, version, path) else null
}

private fun InstalledChange.with(item: ContentItem, columns: InstalledColumns) = when (item) {
    ContentItem.MODEL -> copy(model = columns)
    ContentItem.MODEL_META -> copy(modelMeta = columns)
    ContentItem.SCORER -> copy(scorer = columns)
}
