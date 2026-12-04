package com.alif.app.core.data.content

/** The seed script writes `REPLACE…` until the developer fills in real URLs / hashes. */
private const val PLACEHOLDER_PREFIX = "REPLACE"

fun isPlaceholder(value: String?): Boolean = value.isNullOrBlank() || value.trim().startsWith(PLACEHOLDER_PREFIX)

/**
 * A usable URL or hash, or `null` while it is still a placeholder. Trimmed, because a value pasted into
 * the Firebase console easily picks up a stray space, and " https://…" would break the download.
 */
fun String?.realValueOrNull(): String? = takeUnless(::isPlaceholder)?.trim()
