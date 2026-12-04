package com.alif.app.core.data.repository

import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.local.db.entity.AppConfigEntity
import com.alif.app.core.data.mapper.toDomain
import com.alif.app.core.data.mapper.toEntity
import com.alif.app.core.data.remote.model.AppConfigDoc
import com.alif.app.core.domain.model.ServerConfig
import com.alif.app.core.domain.repository.ConfigRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ConfigRepositoryImpl(private val dao: ContentDao) : ConfigRepository {
    override fun observeConfig(): Flow<ServerConfig> = dao.observeConfig().map { (it ?: defaults).toDomain() }

    override suspend fun current(): ServerConfig = (dao.getConfig() ?: defaults).toDomain()

    private companion object {
        /** The MVP values (schema §3.8), used until `config/app` has been fetched once. */
        val defaults: AppConfigEntity = AppConfigDoc().toEntity(fetchedAt = 0)
    }
}
