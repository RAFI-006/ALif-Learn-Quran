package com.alif.app.core.ui.avatar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import com.alif.app.core.domain.model.TeacherEvent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * The queue of lesson moments the on-screen teacher should react to. The screen's Route sends the
 * ViewModel's teacher effects here; the avatar plays them in order once its rig has loaded, so
 * nothing is lost while it loads.
 */
@Stable
class TeacherCues {
    private val channel = Channel<TeacherEvent>(Channel.BUFFERED)
    val events: Flow<TeacherEvent> = channel.receiveAsFlow()

    fun send(event: TeacherEvent) {
        channel.trySend(event)
    }
}

@Composable
fun rememberTeacherCues(): TeacherCues = remember { TeacherCues() }
