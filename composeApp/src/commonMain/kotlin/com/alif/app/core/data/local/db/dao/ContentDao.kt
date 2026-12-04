package com.alif.app.core.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.alif.app.core.data.local.db.entity.AppConfigEntity
import com.alif.app.core.data.local.db.entity.ContentManifestEntity
import com.alif.app.core.data.local.db.entity.InstalledChange
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.data.local.db.entity.withLocalFrom
import kotlinx.coroutines.flow.Flow

/** Server-owned content caches: `config/app`, `config/manifest`, `responses/{lang}`. Server always wins. */
@Dao
interface ContentDao {
    @Query("SELECT * FROM app_config WHERE id = 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1")
    suspend fun getConfig(): AppConfigEntity?

    @Upsert
    suspend fun upsertConfig(entity: AppConfigEntity)

    @Query("SELECT * FROM content_manifest WHERE id = 1")
    suspend fun getManifest(): ContentManifestEntity?

    @Upsert
    suspend fun upsertManifest(entity: ContentManifestEntity)

    /** Server wins, but the installed versions/paths are read and kept in the same transaction. */
    @Transaction
    suspend fun refreshManifest(fresh: ContentManifestEntity) = upsertManifest(fresh.withLocalFrom(getManifest()))

    /** Changes the installed columns in one transaction. No manifest row yet = nothing to record against. */
    @Transaction
    suspend fun updateInstalled(change: InstalledChange) {
        val row = getManifest() ?: return
        upsertManifest(change.applyTo(row))
    }

    @Query("SELECT * FROM response_lines WHERE lang = :lang")
    suspend fun lines(lang: String): List<ResponseLineEntity>

    @Query("SELECT * FROM response_lines WHERE lang = :lang AND `key` = :key")
    suspend fun line(lang: String, key: String): ResponseLineEntity?

    @Query("SELECT MAX(version) FROM response_lines WHERE lang = :lang")
    suspend fun linesVersion(lang: String): Int?

    @Query("DELETE FROM response_lines WHERE lang = :lang")
    suspend fun deleteLines(lang: String)

    @Upsert
    suspend fun upsertLines(lines: List<ResponseLineEntity>)

    /** Swaps a language's lines in one transaction, so readers never see half a set. */
    @Transaction
    suspend fun replaceLines(lang: String, lines: List<ResponseLineEntity>) {
        deleteLines(lang)
        upsertLines(lines)
    }
}
