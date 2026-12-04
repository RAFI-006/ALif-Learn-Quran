package com.alif.app.core.domain.model

/** What the teacher should say at a lesson moment. [VoicePlaylist] turns it into line keys (schema §3.6). */
sealed interface Speech {
    /** Lesson start: `intro_{letter}` → `say_{letter}`. */
    data class Introduce(val glyph: String) : Speech

    /** "Now you say it": `say_{letter}`. */
    data class Prompt(val glyph: String) : Speech

    /** Exact letter heard: `pass_*`. */
    data object Pass : Speech

    /** Same sound family (a pass with an accent): `close_*` → `tip_{target}`. */
    data class Close(val glyph: String) : Speech

    /**
     * Another letter heard. Tries left: `like_{heard}` → `tip_{target}` → `fail_try_*`;
     * last try: `like_{heard}` → `move_on_*`. [heardGlyph] is `null` when no letter could be named.
     */
    data class Fail(val glyph: String, val heardGlyph: String?, val isLastTry: Boolean) : Speech

    /** Nothing heard (doesn't count as a try): `nothing_*`. */
    data object NothingHeard : Speech
}
