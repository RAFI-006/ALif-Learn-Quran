package com.alif.app.core.data.local.db.entity

import androidx.room.Entity

/** One teacher line from `responses/{lang}` (schema §3.6). [text] keeps the `[tags]`. */
@Entity(tableName = "response_lines", primaryKeys = ["lang", "key"])
data class ResponseLineEntity(
    val lang: String,
    val key: String,
    val text: String,
    val version: Int,
)
