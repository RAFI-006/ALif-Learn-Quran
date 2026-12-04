package com.alif.app.core.domain.model

/** Outcome of one try (schema §3.2 `result`). [UNKNOWN] = a value from a newer app version. */
enum class AttemptResult(val id: String) {
    PASS("pass"),
    CLOSE("close"),
    FAIL("fail"),
    NOTHING_HEARD("nothing_heard"),
    SKIPPED("skipped"),
    CONTINUED_AFTER_MAX_TRIES("continued_after_max_tries"),
    UNKNOWN("unknown");

    companion object {
        fun fromId(id: String?): AttemptResult = entries.firstOrNull { it.id == id } ?: UNKNOWN
    }
}
