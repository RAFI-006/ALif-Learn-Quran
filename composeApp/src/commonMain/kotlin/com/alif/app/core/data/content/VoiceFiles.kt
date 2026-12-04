package com.alif.app.core.data.content

import kotlinx.io.files.Path

/** Where downloaded teacher lines live: `<dir>/<teacherId>/<lang>/<hash>.mp3` (mirrors Storage `tts/`). */
data class VoiceFiles(val dir: String) {
    fun file(teacherId: String, lang: String, hash: String): Path = Path(dir, teacherId, lang, "$hash$EXTENSION")

    private companion object {
        const val EXTENSION = ".mp3"
    }
}
