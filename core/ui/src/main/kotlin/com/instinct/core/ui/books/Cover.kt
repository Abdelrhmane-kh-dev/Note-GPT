package com.instinct.core.ui.books

/** A book cover: either a picture shipped with the app or one unpacked from a package. */
sealed interface Cover {
    /** A drawable resource inside the APK. */
    data class Res(val id: Int) : Cover

    /** An image file on the device, taken from an imported `.rawi` package. */
    data class Path(val path: String) : Cover
}
