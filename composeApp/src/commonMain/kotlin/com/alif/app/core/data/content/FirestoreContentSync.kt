package com.alif.app.core.data.content

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.Clock
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.mapper.toEntities
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.remote.ContentRemoteDataSource
import com.alif.app.core.domain.repository.ManifestRepository
import com.alif.app.core.sync.ContentSync

/**
 * Each sync: `config/app` and `config/manifest` into Room (server wins), then the teacher lines
 * (`responses/{lang}`) when the manifest lists a newer version. The ML files (model, meta, scorer) are
 * fetched by `ModelRepository` when the learner needs them, never here.
 */
class FirestoreContentSync(
    private val remote: ContentRemoteDataSource,
    private val dao: ContentDao,
    private val manifests: ManifestRepository,
    private val clock: Clock,
) : ContentSync {

    override suspend fun refresh(): AppResult<Unit> = runCatchingApp({ AppError.Network(it.message) }) {
        remote.getAppConfig()?.let { dao.upsertConfig(it.toEntity(fetchedAt = clock.now())) }
        remote.getManifest()?.let { dao.refreshManifest(it.toEntity(fetchedAt = clock.now(), previous = null)) }
        val manifest = manifests.current() ?: return@runCatchingApp
        manifest.responseVersions.forEach { (lang, version) -> updateResponses(lang, version) }
    }

    /** Server wins: a newer `responses/{lang}` replaces that language's lines in one transaction. */
    private suspend fun updateResponses(lang: String, version: Int) {
        if ((dao.linesVersion(lang) ?: 0) >= version) return
        val doc = remote.getResponses(lang) ?: return
        dao.replaceLines(lang, doc.copy(lang = lang).toEntities())
    }
}
