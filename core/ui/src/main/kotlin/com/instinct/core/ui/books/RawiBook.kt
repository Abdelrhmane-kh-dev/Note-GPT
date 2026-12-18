package com.instinct.core.ui.books

/**
 * A book read out of a `.rawi` package: the metadata the file carries, the audio parts in
 * playing order, and the page offsets that keep the text and the voice on the same word.
 */
data class RawiBook(
    val id: String,
    val title: String,
    val author: String,
    val narrator: String,
    val language: String,
    val coverEntry: String?,
    val chapters: List<RawiChapter>,
    val audio: List<String>,
    val pages: List<RawiPage>,
    /** Text files the package carries, in reading order: name to content. */
    val text: Map<String, String> = emptyMap(),
) {
    /** The first audio part, which is what a fresh install starts from. */
    val firstPart: String? get() = audio.firstOrNull()
}
