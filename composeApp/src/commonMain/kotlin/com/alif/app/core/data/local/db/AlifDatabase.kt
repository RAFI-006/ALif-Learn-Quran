package com.alif.app.core.data.local.db

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.alif.app.core.data.local.db.dao.AttemptDao
import com.alif.app.core.data.local.db.dao.ContentDao
import com.alif.app.core.data.local.db.dao.FeedbackDao
import com.alif.app.core.data.local.db.dao.ProfileDao
import com.alif.app.core.data.local.db.dao.ProgressDao
import com.alif.app.core.data.local.db.dao.SessionDao
import com.alif.app.core.data.local.db.dao.UserDataDao
import com.alif.app.core.data.local.db.dao.VoiceCacheDao
import com.alif.app.core.data.local.db.entity.AppConfigEntity
import com.alif.app.core.data.local.db.entity.AttemptEntity
import com.alif.app.core.data.local.db.entity.ContentManifestEntity
import com.alif.app.core.data.local.db.entity.PendingFeedbackEntity
import com.alif.app.core.data.local.db.entity.ProfileEntity
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.data.local.db.entity.ResponseLineEntity
import com.alif.app.core.data.local.db.entity.SessionEntity
import com.alif.app.core.data.local.db.entity.VoiceCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/** Room is the source of truth (schema §1, §4). Never stores audio. */
@Database(
    entities = [
        ProfileEntity::class, AttemptEntity::class, ProgressEntity::class, SessionEntity::class,
        ResponseLineEntity::class, AppConfigEntity::class, ContentManifestEntity::class,
        VoiceCacheEntity::class, PendingFeedbackEntity::class,
    ],
    version = AlifDatabase.VERSION,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 2, to = 3)],   // 3: content_manifest local file paths
)
@TypeConverters(Converters::class)
@ConstructedBy(AlifDatabaseConstructor::class)
abstract class AlifDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun attemptDao(): AttemptDao
    abstract fun progressDao(): ProgressDao
    abstract fun sessionDao(): SessionDao
    abstract fun feedbackDao(): FeedbackDao
    abstract fun contentDao(): ContentDao
    abstract fun voiceCacheDao(): VoiceCacheDao
    abstract fun userDataDao(): UserDataDao

    companion object {
        const val FILE_NAME = "alif.db"
        const val VERSION = 3

        /** Version 1 (glyph-keyed, pre-Firebase) only ever held test data on dev phones. */
        const val FIRST_SCHEMA_WITHOUT_MIGRATION = 1
    }
}

// Room generates the actual implementations for each platform.
@Suppress("NO_ACTUAL_FOR_EXPECT", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object AlifDatabaseConstructor : RoomDatabaseConstructor<AlifDatabase> {
    override fun initialize(): AlifDatabase
}

/** Platform code supplies the builder (file path); common code finishes the setup. */
fun buildAlifDatabase(builder: RoomDatabase.Builder<AlifDatabase>): AlifDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .fallbackToDestructiveMigrationFrom(dropAllTables = true, AlifDatabase.FIRST_SCHEMA_WITHOUT_MIGRATION)
        .build()
