package com.alif.app.core.data.mapper

import com.alif.app.core.data.local.db.entity.PendingFeedbackEntity
import com.alif.app.core.data.local.db.entity.SessionEntity
import com.alif.app.core.data.remote.model.FeedbackDoc
import com.alif.app.core.data.remote.model.SessionDoc
import dev.gitlive.firebase.firestore.Timestamp

/** (future) Upload mappers for sessions and feedback. */
fun SessionEntity.toDoc() = SessionDoc(
    sessionId = sessionId, chapterId = chapterId, letterIds = letterIds, startedAt = startedAt.toTimestamp(),
    endedAt = endedAt.toTimestampOrNull(), durationMs = durationMs, attemptsCount = attemptsCount,
    lettersMastered = lettersMastered, appVersion = appVersion, platform = platform,
    syncedAt = Timestamp.ServerTimestamp, schemaVersion = schemaVersion,
)

fun PendingFeedbackEntity.toDoc() = FeedbackDoc(
    feedbackId = feedbackId, uid = uid, category = category, message = message, letterId = letterId,
    appVersion = appVersion, platform = platform, deviceModel = deviceModel, createdAt = createdAt.toTimestamp(),
)
