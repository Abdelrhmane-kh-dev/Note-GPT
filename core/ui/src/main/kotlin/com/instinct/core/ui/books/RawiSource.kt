package com.instinct.core.ui.books

import java.io.File

/** The text file the importer writes next to the package's own files. */
const val TEXT_FILE = "text.json"

/** Puts an imported package on the shelf, with the cover it brought and the text it carries. */
fun RawiBook.toSource(directory: File): BookSource = BookSource(
    id = id,
    asset = if (text.isNotEmpty() || File(directory, TEXT_FILE).isFile) TEXT_FILE else "",
    dir = directory.absolutePath,
    cover = coverEntry
        ?.let { entry -> File(directory, entry).takeIf { it.isFile } }
        ?.let { file -> Cover.Path(file.absolutePath) }
        ?: Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
    fallbackTitle = title,
    fallbackAuthor = author.ifBlank { narrator },
    shelf = Shelf.ToRead,
)
