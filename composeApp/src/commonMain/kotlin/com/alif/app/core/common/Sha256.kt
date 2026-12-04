package com.alif.app.core.common

/**
 * Streaming SHA-256 (FIPS 180-4) in common Kotlin, so downloads are verified the same way on Android
 * and iOS. Feed bytes with [update], then call [hexDigest] once.
 */
class Sha256 {
    private val h = INITIAL_HASH.copyOf()
    private val block = ByteArray(BLOCK_BYTES)
    private val w = IntArray(SCHEDULE_WORDS)
    private var blockLength = 0
    private var totalBytes = 0L

    fun update(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size) {
        for (i in offset until offset + length) {
            block[blockLength++] = bytes[i]
            if (blockLength == BLOCK_BYTES) compressBlock()
        }
        totalBytes += length
    }

    fun hexDigest(): String {
        val bitLength = totalBytes * BITS_PER_BYTE
        update(byteArrayOf(PADDING_START))
        while (blockLength != LENGTH_OFFSET) update(byteArrayOf(0))
        update(ByteArray(LENGTH_BYTES) { (bitLength ushr (BITS_PER_BYTE * (LENGTH_BYTES - 1 - it))).toByte() })
        return h.joinToString("") { it.toUInt().toString(HEX).padStart(HEX_CHARS_PER_WORD, '0') }
    }

    private fun compressBlock() {
        for (t in 0 until WORDS_PER_BLOCK) w[t] = wordAt(t * Int.SIZE_BYTES)
        for (t in WORDS_PER_BLOCK until SCHEDULE_WORDS) w[t] = smallSigma1(w[t - 2]) + w[t - 7] + smallSigma0(w[t - 15]) + w[t - 16]
        val v = h.copyOf()
        for (t in 0 until SCHEDULE_WORDS) round(v, t)
        for (i in h.indices) h[i] += v[i]
        blockLength = 0
    }

    private fun round(v: IntArray, t: Int) {
        val t1 = v[7] + bigSigma1(v[4]) + choose(v[4], v[5], v[6]) + K[t] + w[t]
        val t2 = bigSigma0(v[0]) + majority(v[0], v[1], v[2])
        for (i in 7 downTo 1) v[i] = v[i - 1]
        v[4] += t1
        v[0] = t1 + t2
    }

    private fun wordAt(i: Int): Int =
        (block[i].toInt() and BYTE_MASK shl 24) or (block[i + 1].toInt() and BYTE_MASK shl 16) or
            (block[i + 2].toInt() and BYTE_MASK shl 8) or (block[i + 3].toInt() and BYTE_MASK)

    private companion object {
        const val BLOCK_BYTES = 64
        const val LENGTH_BYTES = 8
        const val LENGTH_OFFSET = BLOCK_BYTES - LENGTH_BYTES
        const val WORDS_PER_BLOCK = 16
        const val SCHEDULE_WORDS = 64
        const val BITS_PER_BYTE = 8
        const val BYTE_MASK = 0xFF
        const val HEX = 16
        const val HEX_CHARS_PER_WORD = 8
        const val PADDING_START: Byte = 0x80.toByte()

        fun choose(x: Int, y: Int, z: Int) = (x and y) xor (x.inv() and z)
        fun majority(x: Int, y: Int, z: Int) = (x and y) xor (x and z) xor (y and z)
        fun bigSigma0(x: Int) = x.rotateRight(2) xor x.rotateRight(13) xor x.rotateRight(22)
        fun bigSigma1(x: Int) = x.rotateRight(6) xor x.rotateRight(11) xor x.rotateRight(25)
        fun smallSigma0(x: Int) = x.rotateRight(7) xor x.rotateRight(18) xor (x ushr 3)
        fun smallSigma1(x: Int) = x.rotateRight(17) xor x.rotateRight(19) xor (x ushr 10)

        val INITIAL_HASH = intArrayOf(
            0x6a09e667, -0x4498517b, 0x3c6ef372, -0x5ab00ac6, 0x510e527f, -0x64fa9774, 0x1f83d9ab, 0x5be0cd19,
        )

        val K = longArrayOf(
            0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
            0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
            0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
            0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
            0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
            0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
            0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
            0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
        ).map { it.toInt() }.toIntArray()
    }
}
