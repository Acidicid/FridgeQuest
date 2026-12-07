package org.example.project.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.SavedRecipe
import org.example.project.domain.repository.SavedRecipesRepository

/** Список збережених рецептів (оновлюється сам, коли база змінюється). */
class ObserveSavedRecipesUseCase(private val repository: SavedRecipesRepository) {
    operator fun invoke(): Flow<List<SavedRecipe>> = repository.observeSavedRecipes()
}

/** Множина id збережених - для стану сердечка в мережевому списку. */
class ObserveSavedRecipeIdsUseCase(private val repository: SavedRecipesRepository) {
    operator fun invoke(): Flow<Set<Int>> = repository.observeSavedIds()
}

/** Натиснули сердечко: не збережено -> зберегти; збережено -> видалити. */
class ToggleSavedRecipeUseCase(private val repository: SavedRecipesRepository) {
    suspend operator fun invoke(recipe: Recipe, isSaved: Boolean) {
        if (isSaved) repository.remove(recipe.id) else repository.save(recipe)
    }
}

class RemoveSavedRecipeUseCase(private val repository: SavedRecipesRepository) {
    suspend operator fun invoke(recipeId: Int) = repository.remove(recipeId)
}
