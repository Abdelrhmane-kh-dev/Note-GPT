package com.instinct.core.ui.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/**
 * Real speech: the Android text-to-speech engine reads the book's own paragraphs.
 * The player's progress comes from the engine's own callbacks, so it follows the voice
 * instead of a timer. When the device has no Arabic voice, [isAvailable] stays false
 * and the player says so instead of pretending to play.
 */
class SpeechEngine(context: Context) {

    private val engine: TextToSpeech = TextToSpeech(context.applicationContext) { }
    private var current = 0
    private var blocks: List<String> = emptyList()
    private var rate: Float = 1f

    var onProgress: (index: Int) -> Unit = {}
    var onFinished: () -> Unit = {}

    val isAvailable: Boolean
        get() = runCatching {
            engine.setLanguage(Locale.forLanguageTag("ar")) != TextToSpeech.LANG_MISSING_DATA &&
                engine.isLanguageAvailable(Locale.forLanguageTag("ar")) >= TextToSpeech.LANG_AVAILABLE
        }.getOrDefault(false)

    init {
        runCatching {
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) = Unit

                override fun onDone(utteranceId: String?) {
                    val index = utteranceId?.toIntOrNull() ?: return
                    if (index >= blocks.lastIndex) onFinished() else onProgress(index + 1)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) = Unit

                override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                    utteranceId?.toIntOrNull()?.let(onProgress)
                }
            })
        }
    }

    /** Reads [paragraphs] from [fromIndex] to the end of the book. */
    fun speak(paragraphs: List<String>, fromIndex: Int, speechRate: Float) {
        blocks = paragraphs
        rate = speechRate.coerceIn(0.5f, 2f)
        current = fromIndex.coerceIn(0, paragraphs.lastIndex.coerceAtLeast(0))
        runCatching {
            engine.setSpeechRate(rate)
            engine.setLanguage(Locale.forLanguageTag("ar"))
            engine.stop()
            paragraphs.drop(current).forEachIndexed { offset, text ->
                engine.speak(text, TextToSpeech.QUEUE_ADD, null, (current + offset).toString())
            }
        }
        onProgress(current)
    }

    /** Stops the voice and keeps the paragraph it reached, so play can resume there. */
    fun pause(): Int {
        runCatching { engine.stop() }
        return current
    }

    fun setRate(speechRate: Float) {
        rate = speechRate.coerceIn(0.5f, 2f)
        runCatching { engine.setSpeechRate(rate) }
    }

    fun shutdown() {
        runCatching { engine.stop() }
        runCatching { engine.shutdown() }
    }
}
