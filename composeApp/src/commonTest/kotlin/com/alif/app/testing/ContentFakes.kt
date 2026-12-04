package com.alif.app.testing

import com.alif.app.core.data.content.FileDownloader
import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.local.db.entity.AppConfigEntity
import com.alif.app.core.data.local.db.entity.ContentManifestEntity
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.data.remote.ContentRemoteDataSource
import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ResponsesDoc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.writeString

class FakeContentRemote(
    var config: AppConfigDoc? = null,
    var manifest: ManifestDoc? = null,
    val responses: MutableMap<String, ResponsesDoc> = mutableMapOf(),
) : ContentRemoteDataSource {
    override suspend fun getAppConfig() = config
    override suspend fun getManifest() = manifest
    override suspend fun getResponses(lang: String) = responses[lang]
}

class FakeContentDao : ContentDao {
    val config = MutableStateFlow<AppConfigEntity?>(null)
    var manifest: ContentManifestEntity? = null
    val lines = mutableMapOf<Pair<String, String>, ResponseLineEntity>()

    override fun observeConfig(): Flow<AppConfigEntity?> = config
    override suspend fun getConfig() = config.value
    override suspend fun upsertConfig(entity: AppConfigEntity) { config.value = entity }
    override suspend fun getManifest() = manifest
    override suspend fun upsertManifest(entity: ContentManifestEntity) { manifest = entity }
    override suspend fun lines(lang: String) = lines.values.filter { it.lang == lang }
    override suspend fun line(lang: String, key: String) = lines[lang to key]
    override suspend fun linesVersion(lang: String) = lines(lang).maxOfOrNull { it.version }
    override suspend fun deleteLines(lang: String) { lines.keys.removeAll { it.first == lang } }
    override suspend fun upsertLines(lines: List<ResponseLineEntity>) = lines.forEach { this.lines[it.lang to it.key] = it }
}

/** Records downloads and writes a small file at the target, like a real download would. */
class FakeDownloader : FileDownloader {
    val downloads = mutableListOf<Triple<String, String?, Path>>()

    override suspend fun download(url: String, sha256: String?, target: Path, onProgress: (Float) -> Unit) {
        downloads += Triple(url, sha256, target)
        target.parent?.let(SystemFileSystem::createDirectories)
        SystemFileSystem.sink(target).buffered().use { it.writeString(url) }
        onProgress(1f)
    }
}
