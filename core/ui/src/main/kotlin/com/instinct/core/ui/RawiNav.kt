package com.instinct.core.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The screen stack: every push, every back, and the direction the motion should take. */
class RawiNav(initial: RawiScreen) {

    private val stack = mutableStateListOf(initial)

    /** True while moving forward, so the transition slides the right way. */
    var forward by mutableStateOf(true)
        private set

    val current: RawiScreen get() = stack.last()

    /** Back on the library is back out of the app, which the owner does not want. */
    val atHome: Boolean get() = stack.size == 1 && stack.last() == RawiScreen.Library

    fun go(next: RawiScreen) {
        forward = true
        stack.add(next)
    }

    fun back() {
        forward = false
        if (stack.size > 1) stack.removeAt(stack.lastIndex)
    }

    /** A back gesture always lands on the library instead of closing the app. */
    fun home() {
        forward = false
        while (stack.size > 1 && stack.last() != RawiScreen.Library) stack.removeAt(stack.lastIndex)
    }
}
