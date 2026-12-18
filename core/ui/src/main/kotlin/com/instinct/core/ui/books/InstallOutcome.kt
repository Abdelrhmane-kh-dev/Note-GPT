package com.instinct.core.ui.books

/** What happened when a `.rawi` file was handed to the importer. */
sealed interface InstallOutcome {

    /** The book is unpacked and on the device. */
    data class Installed(val book: RawiBook) : InstallOutcome

    /** The package carries no cover. The format makes the cover mandatory, so it is refused. */
    data object NoCover : InstallOutcome

    /** The file is not a readable package: no book.json, no title, or a broken archive. */
    data object NotAPackage : InstallOutcome

    /** The person picked something that is not a `.rawi` file at all. */
    data object NotRawiFile : InstallOutcome

    /** مفيش كتاب صوت فقط: حزمة بلا نص مرفوضة. */
    data object NoText : InstallOutcome

    /** PDF ممسوح بلا طبقة نصية. */
    data object ScannedPdf : InstallOutcome
}
