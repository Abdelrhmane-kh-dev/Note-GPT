package com.instinct.core.ui.audio

import android.media.MediaPlayer
import java.io.File

/**
 * Plays the narration a `.rawi` package carries. The parts are real files inside the
 * installed folder, so a book that ships a recording is heard with its own voice instead of
 * the device reading it aloud. Parts play in order: when one ends the next starts, and the
 * page the owner hears is reported through [onPartChanged] so the text follows the voice.
 */
class NarrationPlayer {

    private var player: MediaPlayer? = null
    private var parts: List<File> = emptyList()
    private var index = 0
    private var rate = 1f

    /** Fires with the part now playing, so the reader can turn to the page it belongs to. */
    var onPartChanged: (Int) -> Unit = {}
    var onFinished: () -> Unit = {}

    val isPlaying: Boolean
        get() = runCatching { player?.isPlaying == true }.getOrDefault(false)

    val positionMs: Int
        get() = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)

    val durationMs: Int
        get() = runCatching { player?.duration ?: 0 }.getOrDefault(0)

    /** Starts at [fromPart] and keeps going through the rest of the book. */
    fun play(files: List<File>, fromPart: Int = 0, speed: Float = rate) {
        parts = files
        index = fromPart.coerceIn(0, files.lastIndex.coerceAtLeast(0))
        rate = speed
        startPart()
    }

    fun pause() {
        runCatching { player?.pause() }
    }

    fun resume() {
        val current = player ?: return startPart()
        runCatching { current.start() }
    }

    /** Moves [seconds] through the current part, clamped to it so a skip never jumps parts. */
    fun skip(seconds: Int) {
        val current = player ?: return
        val target = (current.currentPosition + seconds * 1000).coerceAtLeast(0)
        runCatching { current.seekTo(target) }
    }

    /** Jumps to the next recorded part, which is the next chapter the package carries. */
    fun nextPart() {
        if (index < parts.lastIndex) {
            index++
            startPart()
        } else {
            onFinished()
        }
    }

    fun previousPart() {
        if (index > 0) {
            index--
            startPart()
        }
    }

    fun setRate(value: Float) {
        rate = value.coerceIn(0.5f, 2f)
        runCatching {
            player?.let { p ->
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    p.playbackParams = p.playbackParams.setSpeed(rate)
                }
            }
        }
    }

    fun release() {
        runCatching { player?.release() }
        player = null
    }

    private fun startPart() {
        runCatching { player?.release() }
        val file = parts.getOrNull(index) ?: return
        val next = MediaPlayer()
        player = next
        runCatching {
            next.setDataSource(file.absolutePath)
            next.setOnPreparedListener { prepared ->
                prepared.start()
                setRate(rate)
                onPartChanged(index)
            }
            next.setOnCompletionListener {
                if (index < parts.lastIndex) {
                    index++
                    startPart()
                } else {
                    onFinished()
                }
            }
            next.prepareAsync()
        }.onFailure {
            player = null
        }
    }
}
