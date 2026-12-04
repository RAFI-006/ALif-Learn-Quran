package com.alif.app.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LetterIdsTest {
    @Test fun everyAlphabetLetterHasAUniqueId() {
        val ids = Alphabet.letters.map { LetterIds.idOf(it.glyph) }
        assertEquals(28, ids.toSet().size)
        assertEquals(LetterIds.all, ids)
    }

    @Test fun idsMatchSchemaSection9() {
        assertEquals("alif", LetterIds.idOf("ا"))
        assertEquals("hhaa", LetterIds.idOf("ح"))
        assertEquals("ttaa", LetterIds.idOf("ط"))
        assertEquals("zhaa", LetterIds.idOf("ظ"))
        assertEquals("haa", LetterIds.idOf("ه"))
        assertEquals("yaa", LetterIds.idOf("ي"))
    }

    @Test fun glyphRoundTrip() = Alphabet.letters.forEach { assertEquals(it.glyph, LetterIds.glyphOf(LetterIds.idOf(it.glyph))) }

    @Test fun unknownValuesGiveNull() {
        assertNull(LetterIds.glyphOf("ch2_item"))
        assertNull(LetterIds.idOrNull("x"))
        assertNull(LetterIds.idOrNull(null))
    }
}
