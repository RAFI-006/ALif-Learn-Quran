package com.alif.app.core.domain.model

/** One of the 28 letters of Chapter 1. `order` is 1..28 in alphabet order. */
data class ArabicLetter(
    val order: Int,
    val glyph: String,
    val name: String,
    val nameArabic: String,
    val soundArabic: String,
    val hint: String,
)

object Alphabet {
    val letters: List<ArabicLetter> = listOf(
        ArabicLetter(1, "ا", "Alif", "أَلِف", "أَ", "Like the 'a' in father"),
        ArabicLetter(2, "ب", "Baa", "بَاء", "بَ", "Like the 'b' in book"),
        ArabicLetter(3, "ت", "Taa", "تَاء", "تَ", "Like the 't' in tea"),
        ArabicLetter(4, "ث", "Thaa", "ثَاء", "ثَ", "Like the 'th' in think"),
        ArabicLetter(5, "ج", "Jeem", "جِيم", "جَ", "Like the 'j' in jam"),
        ArabicLetter(6, "ح", "Haa", "حَاء", "حَ", "A breathy 'h' from the throat"),
        ArabicLetter(7, "خ", "Khaa", "خَاء", "خَ", "Like the 'ch' in Bach"),
        ArabicLetter(8, "د", "Daal", "دَال", "دَ", "Like the 'd' in door"),
        ArabicLetter(9, "ذ", "Dhaal", "ذَال", "ذَ", "Like the 'th' in this"),
        ArabicLetter(10, "ر", "Raa", "رَاء", "رَ", "A rolled 'r'"),
        ArabicLetter(11, "ز", "Zaay", "زَاي", "زَ", "Like the 'z' in zoo"),
        ArabicLetter(12, "س", "Seen", "سِين", "سَ", "Like the 's' in sun"),
        ArabicLetter(13, "ش", "Sheen", "شِين", "شَ", "Like the 'sh' in ship"),
        ArabicLetter(14, "ص", "Saad", "صَاد", "صَ", "A heavy 's'"),
        ArabicLetter(15, "ض", "Daad", "ضَاد", "ضَ", "A heavy 'd'"),
        ArabicLetter(16, "ط", "Taa (heavy)", "طَاء", "طَ", "A heavy 't'"),
        ArabicLetter(17, "ظ", "Zaa (heavy)", "ظَاء", "ظَ", "A heavy 'th' as in this"),
        ArabicLetter(18, "ع", "Ayn", "عَيْن", "عَ", "A squeezed sound from the throat"),
        ArabicLetter(19, "غ", "Ghayn", "غَيْن", "غَ", "Like a French 'r'"),
        ArabicLetter(20, "ف", "Faa", "فَاء", "فَ", "Like the 'f' in fish"),
        ArabicLetter(21, "ق", "Qaaf", "قَاف", "قَ", "A deep 'k' from the back of the throat"),
        ArabicLetter(22, "ك", "Kaaf", "كَاف", "كَ", "Like the 'k' in kite"),
        ArabicLetter(23, "ل", "Laam", "لَام", "لَ", "Like the 'l' in lamp"),
        ArabicLetter(24, "م", "Meem", "مِيم", "مَ", "Like the 'm' in moon"),
        ArabicLetter(25, "ن", "Noon", "نُون", "نَ", "Like the 'n' in noon"),
        ArabicLetter(26, "ه", "Haa (soft)", "هَاء", "هَ", "Like the 'h' in hat"),
        ArabicLetter(27, "و", "Waaw", "وَاو", "وَ", "Like the 'w' in water"),
        ArabicLetter(28, "ي", "Yaa", "يَاء", "يَ", "Like the 'y' in yes"),
    )

    /** Letters that never join the letter after them, so they only have two shapes. */
    private val nonConnectors = setOf("ا", "د", "ذ", "ر", "ز", "و")

    fun byGlyph(glyph: String): ArabicLetter? = letters.firstOrNull { it.glyph == glyph }
    fun joinsNext(glyph: String): Boolean = glyph !in nonConnectors
    fun next(glyph: String): ArabicLetter? = byGlyph(glyph)?.let { cur -> letters.getOrNull(cur.order) }
}
