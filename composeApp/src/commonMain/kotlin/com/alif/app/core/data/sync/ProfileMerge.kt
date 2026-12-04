package com.alif.app.core.data.sync

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.entity.ProfileEntity

/**
 * Schema §5 profile rule: newest `updatedAt` wins. There are no per-field times, so this works per
 * document. Always taken from the server: the server-only `subscription*` fields. Always joined:
 * `authProviders`. The result is `synced` when it equals the server copy, otherwise `pending`.
 */
fun mergeProfile(local: ProfileEntity?, server: ProfileEntity?): ProfileEntity? = when {
    local == null -> server
    server == null -> local
    else -> newest(local, server).withServerFields(server, local).withSyncAgainst(server)
}

private fun newest(local: ProfileEntity, server: ProfileEntity) =
    if (local.sync.updatedAt >= server.sync.updatedAt) local else server

private fun ProfileEntity.withServerFields(server: ProfileEntity, local: ProfileEntity) = copy(
    subscriptionPlan = server.subscriptionPlan,
    subscriptionStatus = server.subscriptionStatus,
    subscriptionExpiresAt = server.subscriptionExpiresAt,
    authProviders = (local.authProviders + server.authProviders).distinct(),
)

private fun ProfileEntity.withSyncAgainst(server: ProfileEntity): ProfileEntity =
    if (copy(sync = server.sync) == server) {
        copy(sync = server.sync)
    } else {
        copy(sync = sync.copy(syncState = SyncState.PENDING, updatedAt = maxOf(sync.updatedAt, server.sync.updatedAt)))
    }
