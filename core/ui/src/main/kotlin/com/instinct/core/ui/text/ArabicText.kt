package com.instinct.core.ui.text

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit

/**
 * Arabic text rules for every screen.
 *
 * - Figures use tabular numerals (`tnum`) so counters do not jump.
 * - Letter spacing stays unspecified: Arabic is never stretched with tatweel
 *   and never tracked out, both of which break the joins.
 * - Word spacing comes from the font and the layout gaps in Tokens.Spacing.
 */
object ArabicText {

    fun tabular(base: TextStyle): TextStyle = base.copy(
        fontFeatureSettings = "tnum",
        letterSpacing = TextUnit.Unspecified
    )
}
