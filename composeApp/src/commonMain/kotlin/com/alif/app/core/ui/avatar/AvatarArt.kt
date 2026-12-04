package com.alif.app.core.ui.avatar

import com.alif.app.core.common.AppError
import com.alif.app.core.common.AppResult
import com.alif.app.core.common.runCatchingApp
import com.alif.app.core.domain.model.Teacher
import com.alif.app.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/** A teacher's rig plus the behaviour file for the current chapter, read from the bundled JSON. */
class AvatarArt(val rig: AvatarRig, val behaviors: AvatarBehaviors)

private const val CHAPTER_ONE = 1

@OptIn(ExperimentalResourceApi::class)
suspend fun loadAvatarArt(teacher: Teacher, chapter: Int = CHAPTER_ONE): AppResult<AvatarArt> =
    runCatchingApp({ AppError.Storage(it.message) }) {
        val rig = AvatarJson.rig(Res.readBytes("files/avatars/${teacher.rigId}.json").decodeToString())
        val behaviors = AvatarJson.behaviors(Res.readBytes("files/avatars/behaviors/chapter$chapter.json").decodeToString())
        AvatarArt(rig, behaviors)
    }
