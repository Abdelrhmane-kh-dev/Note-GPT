package com.instinct.core.ui

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchitectureTest {

    @Test
    fun `the app module never imports material3 directly`() {
        Konsist.scopeFromProject()
            .files
            .filter { it.path.replace('\\', '/').contains("/app/src/main/") }
            .assertFalse { file ->
                file.hasImport { it.name.startsWith("androidx.compose.material3") }
            }
    }

    @Test
    fun `theme package only contains the generated theme files`() {
        val allowed = setOf("Theme.kt", "Tokens.kt")
        val paths = Konsist.scopeFromProject().files
            .map { it.path.replace('\\', '/') }
            .filter { it.contains("/core/ui/src/main/kotlin/com/instinct/core/ui/theme/") }
        val offending = paths.filterNot { path -> allowed.any { path.endsWith("/$it") } }
        assertTrue("unexpected files in the theme package: $offending (all: $paths)", offending.isEmpty())
    }
}
