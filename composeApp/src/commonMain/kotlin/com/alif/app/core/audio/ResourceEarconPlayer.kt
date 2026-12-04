package com.alif.app.core.audio

import com.alif.app.core.common.AppConfig
import com.alif.app.core.common.DispatcherProvider
import com.alif.app.resources.Res
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Copies each bundled earcon to [dir] once (the players need a file path), then plays it at normal speed
 * through [player]. Returns a moment after the sound ends, once its tail has left the speaker.
 */
class ResourceEarconPlayer(
    private val player: AudioPlayer,
    private val dispatchers: DispatcherProvider,
    private val dir: String,
) : EarconPlayer {

    override suspend fun play(earcon: Earcon) {
        try {
            player.play(fileFor(earcon).toString(), NORMAL_RATE)
            delay(AppConfig.EARCON_SETTLE_MS)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            // A chime that can't play is skipped; the mic still works.
        }
    }

    private suspend fun fileFor(earcon: Earcon): Path = withContext(dispatchers.io) {
        val file = Path(dir, earcon.name.lowercase() + WAV)
        if (!SystemFileSystem.exists(file)) copyFromResources(earcon, file)
        file
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun copyFromResources(earcon: Earcon, file: Path) {
        val bytes = Res.readBytes(earcon.resourcePath)
        SystemFileSystem.createDirectories(Path(dir))
        val partial = Path(dir, file.name + PARTIAL)
        SystemFileSystem.sink(partial).buffered().use { it.write(bytes) }
        SystemFileSystem.atomicMove(partial, file)
    }

    private companion object {
        const val NORMAL_RATE = 1f
        const val WAV = ".wav"
        const val PARTIAL = ".part"
    }
}
