package org.example.project.navigation

import androidx.navigation3.runtime.NavKey

/** Усі екрани застосунку. Back stack у Navigation 3 - це просто список таких ключів. */
sealed interface Route : NavKey {
    data object Onboarding : Route
    data object Auth : Route
    /** Вкладка 1: рецепти з мережі (панель "список"). */
    data object Home : Route
    /** Вкладка 2: рецепти з локальної бази (панель "список"). */
    data object Saved : Route
    /** Деталі рецепта (панель "деталі"). */
    data class RecipeDetail(val recipeId: Int) : Route
}
