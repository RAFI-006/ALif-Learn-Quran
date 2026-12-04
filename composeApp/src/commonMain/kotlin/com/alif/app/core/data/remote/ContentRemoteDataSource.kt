package com.alif.app.core.data.remote

import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.data.remote.model.ManifestDoc
import com.alif.app.core.data.remote.model.ResponsesDoc

/** Read-only content docs (`config/app`, `config/manifest`, `responses/{lang}`). Signed-in users only (security rules). */
interface ContentRemoteDataSource {
    suspend fun getAppConfig(): AppConfigDoc?
    suspend fun getManifest(): ManifestDoc?
    suspend fun getResponses(lang: String): ResponsesDoc?
}
