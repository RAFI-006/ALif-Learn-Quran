package com.alif.app.core.data.sync

import com.alif.app.core.data.local.db.SyncState
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.domain.model.ProgressStatus
import com.alif.app.core.domain.model.masteryOf

/**
 * Schema §5 progress rule — merge, never overwrite: best scores, counts and time = max; status = the
 * more advanced; unlocked/started/mastered = earliest; last practiced = latest; needsReview = either
 * side, cleared only when the other side mastered the letter after the flag was set.
 * The result is `synced` when it equals the server row, otherwise `pending` (it must be uploaded).
 */
fun mergeProgress(local: ProgressEntity?, server: ProgressEntity?): ProgressEntity? = when {
    local == null -> server
    server == null -> local
    else -> merged(local, server).withSyncAgainst(server)
}

private fun merged(local: ProgressEntity, server: ProgressEntity): ProgressEntity {
    val newer = if ((local.lastPracticedAt ?: 0) >= (server.lastPracticedAt ?: 0)) local else server
    val bestP = maxOf(local.bestPronunciationScore, server.bestPronunciationScore)
    val bestH = maxOf(local.bestHandwritingScore, server.bestHandwritingScore)
    return local.copy(
        status = moreAdvanced(local.status, server.status),
        unlockedAt = earliest(local.unlockedAt, server.unlockedAt),
        startedAt = earliest(local.startedAt, server.startedAt),
        masteredAt = earliest(local.masteredAt, server.masteredAt),
        bestPronunciationScore = bestP,
        bestHandwritingScore = bestH,
        lastPronunciationScore = newer.lastPronunciationScore,
        lastHandwritingScore = newer.lastHandwritingScore,
        overallScore = maxOf(local.overallScore, server.overallScore, masteryOf(bestP, bestH)),
        attemptsCount = maxOf(local.attemptsCount, server.attemptsCount),
        passCount = maxOf(local.passCount, server.passCount),
        failCount = maxOf(local.failCount, server.failCount),
        needsReview = mergedNeedsReview(local, server),
        reviewDueAt = newer.reviewDueAt,
        reviewCount = maxOf(local.reviewCount, server.reviewCount),
        timeSpentMs = maxOf(local.timeSpentMs, server.timeSpentMs),
        lastPracticedAt = latest(local.lastPracticedAt, server.lastPracticedAt),
    )
}

private fun mergedNeedsReview(local: ProgressEntity, server: ProgressEntity) = when {
    local.needsReview && server.needsReview -> true
    local.needsReview -> !server.clearsFlagOf(local)
    server.needsReview -> !local.clearsFlagOf(server)
    else -> false
}

/** The flag was set at the latest when the flagging side last practised. */
private fun ProgressEntity.clearsFlagOf(flagged: ProgressEntity): Boolean {
    val mastered = masteredAt ?: return false
    return ProgressStatus.fromId(status) == ProgressStatus.MASTERED && mastered > (flagged.lastPracticedAt ?: 0)
}

private fun ProgressEntity.withSyncAgainst(server: ProgressEntity): ProgressEntity =
    if (copy(sync = server.sync) == server) {
        copy(sync = server.sync)
    } else {
        copy(sync = sync.copy(syncState = SyncState.PENDING, updatedAt = maxOf(sync.updatedAt, server.sync.updatedAt)))
    }

private fun moreAdvanced(a: String, b: String): String =
    if (ProgressStatus.fromId(a).rank >= ProgressStatus.fromId(b).rank) a else b

private fun earliest(a: Long?, b: Long?): Long? = listOfNotNull(a, b).minOrNull()

private fun latest(a: Long?, b: Long?): Long? = listOfNotNull(a, b).maxOrNull()
