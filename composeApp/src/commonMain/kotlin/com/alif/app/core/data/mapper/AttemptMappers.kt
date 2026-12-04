package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.SyncColumns
import com.alif.app.core.data.local.db.entity.AttemptEntity
import com.alif.app.core.data.remote.model.AttemptDoc
import com.alif.app.core.domain.model.Attempt
import com.alif.app.core.domain.model.LessonStep
import com.alif.app.core.domain.model.LetterIds
import com.alif.app.core.platform.DeviceInfo
import dev.gitlive.firebase.firestore.Timestamp
import kotlin.math.roundToInt

/** A new local attempt: the score goes to the column of its step; letters are stored as `letterId`. */
fun Attempt.toEntity(uid: String, attemptId: String, device: DeviceInfo, now: Long) = AttemptEntity(
    attemptId = attemptId, uid = uid, chapterId = LetterIds.CHAPTER_1,
    letterId = LetterIds.idOf(glyph), letterChar = glyph, step = step.id, mode = mode.id,
    attemptNo = attemptNo, countsAsTry = countsAsTry, result = result.id,
    pronunciationScore = score.roundToInt().takeIf { step == LessonStep.SAY },
    heardLetterId = LetterIds.idOrNull(soundedLike ?: glyph).takeIf { heard.isNotBlank() },
    heardTokens = heard.ifBlank { null }, confidence = confidence,
    soundedLikeLetterId = LetterIds.idOrNull(soundedLike), recordingMs = recordingMs, inferenceMs = inferenceMs,
    handwritingScore = score.roundToInt().takeIf { step == LessonStep.WRITE }, strokeCount = strokeCount,
    tracingCoverage = tracingCoverage, startPointOk = startPointOk, directionOk = directionOk,
    timeSpentMs = timeSpentMs, teacherId = teacher.id, responseKeys = responseKeys,
    modelVersion = modelVersion, scorerVersion = scorerVersion, appVersion = device.appVersion,
    platform = device.platform, deviceModel = device.deviceModel, osVersion = device.osVersion,
    createdAt = createdAtMillis, sync = SyncColumns.pending(now),
)

/** For upload with `set(merge = true)` under the same id, so a retry never duplicates. */
fun AttemptEntity.toDoc() = AttemptDoc(
    attemptId = attemptId, sessionId = sessionId, chapterId = chapterId, letterId = letterId,
    letterChar = letterChar, lessonItemId = lessonItemId, step = step, mode = mode, attemptNo = attemptNo,
    countsAsTry = countsAsTry, result = result, pronunciationScore = pronunciationScore,
    heardLetterId = heardLetterId, heardTokens = heardTokens, confidence = confidence,
    soundedLikeLetterId = soundedLikeLetterId, recordingMs = recordingMs, inferenceMs = inferenceMs,
    handwritingScore = handwritingScore, strokeCount = strokeCount, tracingCoverage = tracingCoverage,
    startPointOk = startPointOk, directionOk = directionOk, timeSpentMs = timeSpentMs, teacherId = teacherId,
    responseKeys = responseKeys, misheardFlag = misheardFlag, misheardAt = misheardAt.toTimestampOrNull(),
    modelVersion = modelVersion, scorerVersion = scorerVersion, appVersion = appVersion, platform = platform,
    deviceModel = deviceModel, osVersion = osVersion, createdAt = createdAt.toTimestamp(),
    syncedAt = Timestamp.ServerTimestamp, schemaVersion = schemaVersion,
)

fun AttemptDoc.toEntity(uid: String, now: Long): AttemptEntity {
    val created = createdAt.toMillisOrNull() ?: now
    return AttemptEntity(
        attemptId = attemptId, uid = uid, sessionId = sessionId, chapterId = chapterId, letterId = letterId,
        letterChar = letterChar, lessonItemId = lessonItemId, step = step, mode = mode, attemptNo = attemptNo,
        countsAsTry = countsAsTry, result = result, pronunciationScore = pronunciationScore,
        heardLetterId = heardLetterId, heardTokens = heardTokens, confidence = confidence,
        soundedLikeLetterId = soundedLikeLetterId, recordingMs = recordingMs, inferenceMs = inferenceMs,
        handwritingScore = handwritingScore, strokeCount = strokeCount, tracingCoverage = tracingCoverage,
        startPointOk = startPointOk, directionOk = directionOk, timeSpentMs = timeSpentMs, teacherId = teacherId,
        responseKeys = responseKeys, misheardFlag = misheardFlag, misheardAt = misheardAt.toMillisOrNull(),
        modelVersion = modelVersion, scorerVersion = scorerVersion, appVersion = appVersion, platform = platform,
        deviceModel = deviceModel, osVersion = osVersion, createdAt = created, schemaVersion = schemaVersion,
        sync = SyncColumns.synced(updatedAt = created, now = now),
    )
}
