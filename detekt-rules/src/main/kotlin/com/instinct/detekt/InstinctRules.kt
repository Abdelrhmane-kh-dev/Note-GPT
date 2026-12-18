package com.instinct.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtFile

private val HEX_COLOR = Regex("""Color\(0x[0-9A-Fa-f]{8}\)""")
private val DP_LITERAL = Regex("""\b(?!0\.dp\b|1\.dp\b)\d+(\.\d+)?\.dp\b""")

private val GENERATED_THEME_FILES = setOf("Theme.kt", "Tokens.kt")

/** detekt hands us the whole path in KtFile.name, so compare the last segment. */
private fun isGeneratedThemeFile(file: KtFile): Boolean =
    file.name.substringAfterLast('/').substringAfterLast('\\') in GENERATED_THEME_FILES

class DirectColorUsage(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = "DirectColorUsage",
        severity = Severity.Defect,
        description = "Colours must come from the generated Theme.kt, never from a literal.",
        debt = Debt.TEN_MINS
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        // Only screen and feature code is checked; the generated theme owns the literals.
        val path = file.name.replace('\\', '/')
        if (!path.contains("/screens/") && !path.contains("/feature") && !path.contains("/ui/")) return
        // The generated theme is the one place that is allowed to hold literals.
        if (isGeneratedThemeFile(file) || path.contains("/theme/")) return
        if (HEX_COLOR.containsMatchIn(file.text)) {
            report(CodeSmell(issue, Entity.from(file), "Hard-coded colour literal."))
        }
    }
}

class DirectSpacingUsage(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = "DirectSpacingUsage",
        severity = Severity.Defect,
        description = "Spacing and sizes must come from the generated Tokens.kt.",
        debt = Debt.TEN_MINS
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        if (isGeneratedThemeFile(file)) return
        if (DP_LITERAL.containsMatchIn(file.text)) {
            report(CodeSmell(issue, Entity.from(file), "Literal .dp value. Use Tokens.kt."))
        }
    }
}


private val DEFAULT_ICON_IMPORT = Regex("""(?m)^\s*import\s+androidx\.compose\.material\.icons""")
private val DEFAULT_BAR_CALL = Regex("""\b(TopAppBar|BottomAppBar|NavigationBar)\s*\(\s*""")

/** One icon family only: the project's own vector drawables. */
class DefaultMaterialIconUsage(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = "DefaultMaterialIconUsage",
        severity = Severity.Defect,
        description = "Icons come from the project's single vector icon family, never from material-icons.",
        debt = Debt.TEN_MINS
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        if (DEFAULT_ICON_IMPORT.containsMatchIn(file.text)) {
            report(CodeSmell(issue, Entity.from(file), "material-icons import. Use the project icon family."))
        }
    }
}

/** Material3 is an engineering base; its opinionated bars are not used in screens. */
class DefaultMaterialBarUsage(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = "DefaultMaterialBarUsage",
        severity = Severity.Defect,
        description = "TopAppBar, BottomAppBar and NavigationBar are not used; build our own over Surface.",
        debt = Debt.TEN_MINS
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        if (DEFAULT_BAR_CALL.containsMatchIn(file.text)) {
            report(CodeSmell(issue, Entity.from(file), "Default Material bar in a screen."))
        }
    }
}


// One line is allowed only through AutoSizeText, which shrinks the type before it cuts.
private val ONE_LINE_ELLIPSIS = Regex("""maxLines\s*=\s*1[\s\S]{0,80}TextOverflow\.Ellipsis""")
private val AUTOSIZE_FILE = "AutoSizeText.kt"

/** Arabic titles never collapse to one ellipsised line: the words lose their meaning. */
class TruncatedArabicTitle(config: Config = Config.empty) : Rule(config) {
    override val issue = Issue(
        id = "TruncatedArabicTitle",
        severity = Severity.Defect,
        description = "Arabic titles use maxLines 2 or more; a single ellipsised line is banned.",
        debt = Debt.FIVE_MINS
    )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        if (!file.name.endsWith(AUTOSIZE_FILE) && ONE_LINE_ELLIPSIS.containsMatchIn(file.text)) {
            report(CodeSmell(issue, Entity.from(file), "One-line ellipsised text in Arabic UI."))
        }
    }
}

class InstinctRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "instinct"

    override fun instance(config: Config): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            DirectColorUsage(config),
            DirectSpacingUsage(config),
            DefaultMaterialIconUsage(config),
            DefaultMaterialBarUsage(config),
            TruncatedArabicTitle(config)
        )
    )
}
