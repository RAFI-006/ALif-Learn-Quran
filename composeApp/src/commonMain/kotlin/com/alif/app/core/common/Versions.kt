package com.alif.app.core.common

private val numberRuns = Regex("\\d+")

/**
 * Compares the numbers inside two version strings, ignoring prefixes:
 * `alif-phoneme-1.10.0` > `alif-phoneme-1.9.2`, `1.1` == `1.1.0`. Negative / 0 / positive like `compareTo`.
 */
fun compareVersions(a: String, b: String): Int {
    val x = numberRuns.findAll(a).map { it.value.toLong() }.toList()
    val y = numberRuns.findAll(b).map { it.value.toLong() }.toList()
    return (0 until maxOf(x.size, y.size))
        .map { (x.getOrNull(it) ?: 0L).compareTo(y.getOrNull(it) ?: 0L) }
        .firstOrNull { it != 0 } ?: 0
}

/** `true` when [remote] should replace [installed] (nothing installed yet counts as older). */
fun isNewerVersion(remote: String, installed: String?): Boolean = installed == null || compareVersions(remote, installed) > 0
