package com.instinct.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement

class DesignSystemDetector : Detector(), SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler = object : UElementHandler() {
        override fun visitCallExpression(node: UCallExpression) {
            val name = node.methodName ?: return
            if (name != "Text" && name != "BasicText") return
            for (argument in node.valueArguments) {
                val text = argument.sourcePsi?.text ?: continue
                if (text.contains(".sp") || text.startsWith("Color(")) {
                    context.report(
                        ISSUE,
                        node,
                        context.getLocation(node),
                        "Typography and colour must come from MaterialTheme, not a literal in $name()."
                    )
                    return
                }
            }
        }
    }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "DesignSystemLiteral",
            briefDescription = "Literal colour or font size in a text composable",
            explanation = "Colours and font sizes come from the generated theme.",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR,
            implementation = Implementation(DesignSystemDetector::class.java, Scope.JAVA_FILE_SCOPE)
        )
    }
}
