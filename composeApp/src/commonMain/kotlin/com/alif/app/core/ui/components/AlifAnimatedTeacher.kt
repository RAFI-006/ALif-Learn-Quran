package com.alif.app.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.alif.app.core.common.AppResult
import com.alif.app.core.domain.model.Teacher
import com.alif.app.core.ui.avatar.AvatarArt
import com.alif.app.core.ui.avatar.AvatarCanvas
import com.alif.app.core.ui.avatar.AvatarController
import com.alif.app.core.ui.avatar.TeacherCues
import com.alif.app.core.ui.avatar.loadAvatarArt
import com.alif.app.resources.Res
import com.alif.app.resources.cd_teacher
import com.alif.app.resources.teacher_khurram
import com.alif.app.resources.teacher_noor
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The code-drawn, animated teacher (breathing, blinking, moods, reactions). It plays the lesson
 * moments sent to [cues] and leans in while the learner speaks ([attention] = mic level 0..1).
 * No voice yet: the mouth only moves with the face's expressions.
 * Sized by [modifier]; the figure keeps its 5:6 proportions and is centred.
 */
@Composable
fun AlifAnimatedTeacher(
    teacher: Teacher,
    cues: TeacherCues,
    modifier: Modifier = Modifier,
    attention: Float = 0f,
) {
    val art by produceState<AvatarArt?>(null, teacher) { value = (loadAvatarArt(teacher) as? AppResult.Success)?.data }
    val label = stringResource(Res.string.cd_teacher, stringResource(teacher.displayName))
    val loaded = art ?: return Box(modifier)
    val controller = remember(loaded) { AvatarController(loaded.rig, loaded.behaviors) }
    LaunchedEffect(controller) { cues.events.collect { controller.onEvent(it.key) } }
    SideEffect { controller.setAttention(attention) }
    AvatarCanvas(controller, modifier.semantics { contentDescription = label })
}

/** The teacher's name, as shown on captions. */
val Teacher.displayName: StringResource
    get() = when (this) {
        Teacher.NOOR -> Res.string.teacher_noor
        Teacher.KHURRAM -> Res.string.teacher_khurram
    }
