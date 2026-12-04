package com.alif.app.core.sync

import com.alif.app.core.common.AppResult

/** Refreshes server-owned content (config, manifest, small ML files). Server always wins. */
fun interface ContentSync {
    suspend fun refresh(): AppResult<Unit>
}
