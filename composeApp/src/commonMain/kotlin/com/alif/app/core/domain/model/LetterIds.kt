package com.alif.app.core.domain.model

/**
 * The one place that maps the app's letter glyphs (used by the scorer JSON and the UI) to the schema
 * `letterId`s (schema §9), which Room, Firestore and the voice-line keys (`tip_baa`) use.
 */
object LetterIds {
    const val CHAPTER_1 = "ch1_alphabet"

    private val idByGlyph: Map<String, String> = linkedMapOf(
        "ا" to "alif", "ب" to "baa", "ت" to "taa", "ث" to "thaa", "ج" to "jeem", "ح" to "hhaa", "خ" to "khaa",
        "د" to "daal", "ذ" to "dhaal", "ر" to "raa", "ز" to "zaay", "س" to "seen", "ش" to "sheen", "ص" to "saad",
        "ض" to "daad", "ط" to "ttaa", "ظ" to "zhaa", "ع" to "ayn", "غ" to "ghayn", "ف" to "faa", "ق" to "qaaf",
        "ك" to "kaaf", "ل" to "laam", "م" to "meem", "ن" to "noon", "ه" to "haa", "و" to "waaw", "ي" to "yaa",
    )
    private val glyphById: Map<String, String> = idByGlyph.entries.associate { (glyph, id) -> id to glyph }

    val all: List<String> get() = idByGlyph.values.toList()

    fun idOf(glyph: String): String = requireNotNull(idByGlyph[glyph]) { "No letterId for glyph '$glyph'" }

    fun idOrNull(glyph: String?): String? = glyph?.let(idByGlyph::get)

    fun glyphOf(letterId: String): String? = glyphById[letterId]
}
