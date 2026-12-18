package com.instinct.core.ui.text

import java.util.Locale

/** Number strings the app shows. Figures stay Latin, as on the approved library screen. */
object Numerals {

    /** Renders [value] with thousands grouped, e.g. 96000 -> 96,000. */
    fun of(value: Int): String = of(String.format(Locale.US, "%,d", value))

    /** Normalizes Arabic-Indic digits to 0-9; punctuation and signs are kept. */
    fun of(text: String): String = text.map { ch ->
        when (ch) {
            in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
            in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')
            else -> ch
        }
    }.joinToString("")

    /**
     * A clock label for [totalSeconds], e.g. 258 -> 4:18. The figures are wrapped in a
     * left-to-right isolate so the colon keeps its place inside an RTL line.
     */
    /** "3 أبواب" / "12 بابًا": the Arabic plural a chapter counter needs. */
    fun chapters(count: Int): String = when {
        count in 3..10 -> of(count) + " أبواب"
        count > 10 -> of(count) + " بابًا"
        else -> of(count) + " باب"
    }

    fun duration(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val minutes = safe / 60
        val seconds = safe % 60
        return "\u2066" + minutes + ":" + seconds.toString().padStart(2, '0') + "\u2069"
    }
}
