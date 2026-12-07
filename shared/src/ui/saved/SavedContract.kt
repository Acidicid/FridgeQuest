package org.example.project.ui.saved

import org.example.project.domain.model.SavedRecipe

data class SavedState(
    val isLoading: Boolean = true,
    val recipes: List<SavedRecipe> = emptyList(),
)

sealed interface SavedIntent {
    /** Натиснули заповнене сердечко - прибрати з бази. */
    data class RemoveClicked(val recipeId: Int) : SavedIntent
}

/** Разових подій поки немає (відкриття рецепта йде прямо через навігацію). */
sealed interface SavedEffect
