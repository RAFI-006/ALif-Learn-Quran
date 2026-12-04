package com.alif.app.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class Sha256Test {
    private fun sha(text: String) = Sha256().apply { update(text.encodeToByteArray()) }.hexDigest()

    @Test fun knownVectors() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", sha(""))
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", sha("abc"))
        assertEquals(
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1",
            sha("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"),
        )
    }

    @Test fun chunkedInputGivesTheSameHash() {
        val data = ByteArray(200_003) { (it * 31).toByte() }
        val whole = Sha256().apply { update(data) }.hexDigest()
        val chunked = Sha256().apply { data.toList().chunked(4_099).forEach { update(it.toByteArray()) } }.hexDigest()
        assertEquals(whole, chunked)
    }
}
