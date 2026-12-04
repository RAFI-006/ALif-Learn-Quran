package com.alif.app.core.data.local.db

import androidx.room.TypeConverter
import com.alif.app.core.data.local.db.entity.AvatarColumns
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

/** Lists and maps are stored as JSON strings (schema §4); enums as their lowercase id. */
class Converters {
    @TypeConverter fun syncStateToText(value: SyncState): String = value.id

    @TypeConverter fun textToSyncState(value: String): SyncState = SyncState.fromId(value)

    @TypeConverter fun stringsToText(value: List<String>): String = json.encodeToString(strings, value)

    @TypeConverter fun textToStrings(value: String): List<String> = json.decodeFromString(strings, value)

    @TypeConverter fun flagsToText(value: Map<String, Boolean>): String = json.encodeToString(flags, value)

    @TypeConverter fun textToFlags(value: String): Map<String, Boolean> = json.decodeFromString(flags, value)

    @TypeConverter fun versionsToText(value: Map<String, Int>): String = json.encodeToString(versions, value)

    @TypeConverter fun textToVersions(value: String): Map<String, Int> = json.decodeFromString(versions, value)

    @TypeConverter fun avatarsToText(value: Map<String, AvatarColumns>): String = json.encodeToString(avatars, value)

    @TypeConverter fun textToAvatars(value: String): Map<String, AvatarColumns> = json.decodeFromString(avatars, value)

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
        val strings: KSerializer<List<String>> = serializer()
        val flags: KSerializer<Map<String, Boolean>> = serializer()
        val versions: KSerializer<Map<String, Int>> = serializer()
        val avatars: KSerializer<Map<String, AvatarColumns>> = serializer()
    }
}
