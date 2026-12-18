package com.instinct.core.ui.books

/**
 * A book the app ships: the file in the APK, its cover, and where the text came from.
 * Every entry is a public-domain work; the library holds nothing else.
 */
data class BookSource(
    val id: String,
    val asset: String,
    val cover: Cover,
    val fallbackTitle: String,
    val fallbackAuthor: String,
    val shelf: Shelf = Shelf.ToRead,
    val category: String = "أدب",
    /** Set for an imported book: the folder its text and audio live in. */
    val dir: String? = null,
)

/** Where a book sits on the owner's shelves. */
enum class Shelf { Reading, Favorite, Finished, ToRead }

/** The public-domain books that make up the library. */
val shippedBooks: List<BookSource> = listOf(
    BookSource(
        id = "tawq",
        asset = "books/tawq.json",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_tawq),
        fallbackTitle = "طوق الحمامة في الألفة والألاف",
        fallbackAuthor = "ابن حزم الأندلسي",
        shelf = Shelf.Reading,
        category = "أدب",
    ),
    BookSource(
        id = "kalila",
        asset = "books/kalila.json",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_kalila),
        fallbackTitle = "كليلة ودمنة",
        fallbackAuthor = "عبد الله بن المقفع",
        category = "أدب",
    ),
    BookSource(
        id = "hayy",
        asset = "books/hayy.json",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_hayy),
        fallbackTitle = "حي بن يقظان",
        fallbackAuthor = "ابن طفيل",
        category = "فلسفة",
    ),
)

/** اختيارات مان العشرة؛ على الرف بأسمائها، ونصها بيتحمّل لما يوصله ملفه. */
val ownerBooks: List<BookSource> = listOf(
    BookSource(
        id = "dare",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "DARE",
        fallbackAuthor = "Barry McDonagh",
        category = "اختيار مان",
    ),
    BookSource(
        id = "procrastination",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "حل لغز التسويف",
        fallbackAuthor = "Timothy Pychyl",
        category = "اختيار مان",
    ),
    BookSource(
        id = "confidence-gap",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "أزمة الثقة",
        fallbackAuthor = "Russ Harris",
        category = "اختيار مان",
    ),
    BookSource(
        id = "hungry-brain",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "العقل الجائع",
        fallbackAuthor = "Stephan Guyenet",
        category = "اختيار مان",
    ),
    BookSource(
        id = "naba",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "النبأ العظيم",
        fallbackAuthor = "محمد عبد الله دراز",
        category = "اختيار مان",
    ),
    BookSource(
        id = "sayd",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "صيد الخاطر",
        fallbackAuthor = "ابن الجوزي",
        category = "اختيار مان",
    ),
    BookSource(
        id = "breath",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "عندما يصير الهواء",
        fallbackAuthor = "Paul Kalanithi",
        category = "اختيار مان",
    ),
    BookSource(
        id = "feynman",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "ألا تمزح يا سيد فاينمان",
        fallbackAuthor = "Richard Feynman",
        category = "اختيار مان",
    ),
    BookSource(
        id = "ten-little",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "ثم لم يبق أحد",
        fallbackAuthor = "أغاثا كريستي",
        category = "اختيار مان",
    ),
    BookSource(
        id = "algernon",
        asset = "",
        cover = Cover.Res(com.instinct.core.ui.R.drawable.cover_imported),
        fallbackTitle = "زهور لألجيرنون",
        fallbackAuthor = "Daniel Keyes",
        category = "اختيار مان",
    ),
)
