package com.alif.app.core.ui.ext

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle

/**
 * This sentence with [part] styled by [style] — e.g. an Arabic word set in Amiri inside a translated
 * sentence. Works in every language because the word is found, not positioned by hand.
 */
fun String.withStyledPart(part: String, style: SpanStyle): AnnotatedString {
    val start = indexOf(part)
    if (part.isEmpty() || start < 0) return AnnotatedString(this)
    return AnnotatedString(this, spanStyles = listOf(AnnotatedString.Range(style, start, start + part.length)))
}
