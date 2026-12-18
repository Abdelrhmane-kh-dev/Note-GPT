package com.instinct.core.ui.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.instinct.core.ui.R

/**
 * The single icon family of the project: Material Symbols Rounded vector drawables in
 * core/ui/src/main/res/drawable, read through this object. No screen imports
 * androidx.compose.material.icons; the detekt rule DefaultMaterialIconUsage enforces that.
 */
object InstinctIcons {

    @Composable
    fun search(): Painter {
        return painterResource(id = R.drawable.ic_search)
    }

    @Composable
    fun settings(): Painter {
        return painterResource(id = R.drawable.ic_settings)
    }

    @Composable
    fun library(): Painter {
        return painterResource(id = R.drawable.ic_library)
    }

    @Composable
    fun bookOpen(): Painter {
        return painterResource(id = R.drawable.ic_book_open)
    }

    @Composable
    fun plus(): Painter {
        return painterResource(id = R.drawable.ic_plus)
    }

    @Composable
    fun star(): Painter {
        return painterResource(id = R.drawable.ic_star)
    }

    @Composable
    fun starFilled(): Painter {
        return painterResource(id = R.drawable.ic_star_filled)
    }

    @Composable
    fun chevronLeft(): Painter {
        return painterResource(id = R.drawable.ic_chevron_left)
    }

    @Composable
    fun check(): Painter {
        return painterResource(id = R.drawable.ic_check)
    }

    @Composable
    fun home(): Painter {
        return painterResource(id = R.drawable.ic_home)
    }

    @Composable
    fun bookmark(): Painter {
        return painterResource(id = R.drawable.ic_bookmark)
    }

    @Composable
    fun favourite(): Painter {
        return painterResource(id = R.drawable.ic_favourite)
    }

    @Composable
    fun headphones(): Painter {
        return painterResource(id = R.drawable.ic_headphones)
    }

    @Composable
    fun bell(): Painter {
        return painterResource(id = R.drawable.ic_bell)
    }

    @Composable
    fun person(): Painter {
        return painterResource(id = R.drawable.ic_person)
    }

    @Composable
    fun play(): Painter {
        return painterResource(id = R.drawable.ic_play)
    }

    @Composable
    fun pause(): Painter {
        return painterResource(id = R.drawable.ic_pause)
    }
}
