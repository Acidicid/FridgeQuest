package org.example.project.ui.recipe

import org.example.project.domain.model.AppError
import org.example.project.domain.model.Recipe

data class RecipeDetailState(
    val isLoading: Boolean = true,
    val recipe: Recipe? = null,
    val error: AppError? = null,
)

sealed interface RecipeDetailIntent {
    data object RetryClicked : RecipeDetailIntent
}

/** Подій для UI тут поки немає, тому Effect порожній. */
sealed interface RecipeDetailEffect
