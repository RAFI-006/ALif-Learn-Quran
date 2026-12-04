package com.alif.app.ml.model

import okio.Path

/**
 * Downloaded ML files under `<appFiles>/models`:
 * `tmp/<file>.part` (+ `.part.version`) while downloading, `<version>/<file>` once verified.
 */
class ModelStore(val root: Path) {
    val tmp: Path get() = root / TMP_FOLDER

    fun part(fileName: String): Path = tmp / "$fileName$PART_SUFFIX"

    /** Which manifest version the `.part` belongs to; a different version means start again. */
    fun partVersion(fileName: String): Path = tmp / "$fileName$PART_SUFFIX$VERSION_SUFFIX"

    fun installed(version: String, fileName: String): Path = root / folderName(version) / fileName

    private fun folderName(version: String): String = version.replace(UNSAFE_CHARS, "_").ifBlank { "_" }

    private companion object {
        const val TMP_FOLDER = "tmp"
        const val PART_SUFFIX = ".part"
        const val VERSION_SUFFIX = ".version"
        val UNSAFE_CHARS = Regex("[^A-Za-z0-9._-]")
    }
}
