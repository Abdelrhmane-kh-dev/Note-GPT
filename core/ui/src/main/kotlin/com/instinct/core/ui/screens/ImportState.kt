package com.instinct.core.ui.screens

import com.instinct.core.ui.books.Cover

/** What the import screen is showing right now. Null on the controller means no import is running. */
sealed interface ImportState {

    /** The package is being unpacked. [fileName] is what the person picked. */
    data class Unpacking(val fileName: String) : ImportState

    /** The file was refused. [reason] says plainly what was wrong with it. */
    data class Failed(val reason: String, val fileName: String) : ImportState

    /** The book is installed and on the shelf. */
    data class Landed(val bookId: String, val title: String, val author: String, val cover: Cover?) : ImportState
}
