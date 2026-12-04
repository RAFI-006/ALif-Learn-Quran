package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.data.local.db.entity.ProgressEntity
import com.alif.app.core.data.remote.model.ProgressDoc
import com.alif.app.core.domain.model.LetterIds
import com.alif.app.core.domain.model.LetterProgress
import com.alif.app.core.domain.model.ProgressStatus
import dev.gitlive.firebase.firestore.Timestamp

/** `null` for a letterId this app version doesn't know (e.g. a later chapter). */
fun ProgressEntity.toDomainOrNull(): LetterProgress? = LetterIds.glyphOf(letterId)?.let { glyph ->
    LetterProgress(
        glyph = glyph,
        pronunciationScore = bestPronunciationScore.takeIf { it > 0 },
        handwritingScore = bestHandwritingScore.takeIf { it > 0 },
        attempts = attemptsCount,
        needsReview = needsReview,
        mastered = ProgressStatus.fromId(status) == ProgressStatus.MASTERED,
    )
}

/**
 * Applies the lesson's new [progress] to this row (or a new one). Status never goes back,
 * and the first `startedAt` / `masteredAt` are kept.
 */
fun ProgressEntity?.updatedWith(progress: LetterProgress, uid: String, now: Long): ProgressEntity {
    val base = this ?: newProgress(uid, LetterIds.idOf(progress.glyph), now)
    return base.copy(
        status = moreAdvanced(ProgressStatus.fromId(base.status), progress.status()).id,
        startedAt = base.startedAt ?: now.takeIf { progress.attempts > 0 },
        masteredAt = base.masteredAt ?: now.takeIf { progress.mastered },
        bestPronunciationScore = progress.pronunciationScore ?: 0,
        bestHandwritingScore = progress.handwritingScore ?: 0,
        overallScore = progress.masteryPercent,
        attemptsCount = progress.attempts,
        needsReview = progress.needsReview,
        lastPracticedAt = now,
        sync = base.sync.touched(now),
    )
}

fun ProgressEntity.toDoc() = ProgressDoc(
    letterId = letterId, chapterId = chapterId, status = status, unlockedAt = unlockedAt.toTimestampOrNull(),
    startedAt = startedAt.toTimestampOrNull(), masteredAt = masteredAt.toTimestampOrNull(),
    bestPronunciationScore = bestPronunciationScore, bestHandwritingScore = bestHandwritingScore,
    lastPronunciationScore = lastPronunciationScore, lastHandwritingScore = lastHandwritingScore,
    overallScore = overallScore, attemptsCount = attemptsCount, passCount = passCount, failCount = failCount,
    needsReview = needsReview, reviewDueAt = reviewDueAt.toTimestampOrNull(), reviewCount = reviewCount,
    timeSpentMs = timeSpentMs, lastPracticedAt = lastPracticedAt.toTimestampOrNull(),
    updatedAt = sync.updatedAt.toTimestamp(), syncedAt = Timestamp.ServerTimestamp, schemaVersion = schemaVersion,
)

fun ProgressDoc.toEntity(uid: String, now: Long) = ProgressEntity(
    uid = uid, letterId = letterId, chapterId = chapterId, status = status, unlockedAt = unlockedAt.toMillisOrNull(),
    startedAt = startedAt.toMillisOrNull(), masteredAt = masteredAt.toMillisOrNull(),
    bestPronunciationScore = bestPronunciationScore, bestHandwritingScore = bestHandwritingScore,
    lastPronunciationScore = lastPronunciationScore, lastHandwritingScore = lastHandwritingScore,
    overallScore = overallScore, attemptsCount = attemptsCount, passCount = passCount, failCount = failCount,
    needsReview = needsReview, reviewDueAt = reviewDueAt.toMillisOrNull(), reviewCount = reviewCount,
    timeSpentMs = timeSpentMs, lastPracticedAt = lastPracticedAt.toMillisOrNull(), schemaVersion = schemaVersion,
    sync = SyncColumns.synced(updatedAt = updatedAt.toMillisOrNull() ?: now, now = now),
)

private fun newProgress(uid: String, letterId: String, now: Long) = ProgressEntity(
    uid = uid, letterId = letterId, chapterId = LetterIds.CHAPTER_1, status = ProgressStatus.UNLOCKED.id,
    unlockedAt = now, sync = SyncColumns.pending(now),
)

private fun LetterProgress.status(): ProgressStatus = when {
    mastered -> ProgressStatus.MASTERED
    attempts > 0 -> ProgressStatus.IN_PROGRESS
    else -> ProgressStatus.UNLOCKED
}

private fun moreAdvanced(a: ProgressStatus, b: ProgressStatus) = if (a.rank >= b.rank) a else b
