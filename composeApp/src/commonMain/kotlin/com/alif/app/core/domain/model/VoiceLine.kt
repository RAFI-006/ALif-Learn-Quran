package com.alif.app.core.domain.model

/**
 * One teacher line ready to speak. [text] is the `responses/{lang}` text with its ElevenLabs `[tags]`;
 * [filePath] is the cached MP3, or `null` when the line isn't on the phone and couldn't be fetched
 * (then the caption is shown without sound, schema §6).
 */
data class VoiceLine(
    val key: String,
    val text: String,
    val filePath: String?,
) {
    /** What the learner reads: the text without `[warmly]`-style audio tags. */
    val caption: String get() = text.replace(AUDIO_TAG, "").replace(EXTRA_SPACES, " ").trim()

    private companion object {
        val AUDIO_TAG = Regex("""\[[^\]]*]""")
        val EXTRA_SPACES = Regex("""\s+""")
    }
}
