package org.example.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.SavedRecipe

/**
 * Локальне сховище збережених рецептів.
 * Android і Desktop - Room (SQLite), Web - проста реалізація через налаштування.
 * Use case-и й UI про це не знають: вони бачать лише цей інтерфейс.
 */
interface SavedRecipesRepository {
    fun observeSavedRecipes(): Flow<List<SavedRecipe>>
    fun observeSavedIds(): Flow<Set<Int>>
    suspend fun save(recipe: Recipe)
    suspend fun remove(recipeId: Int)
}
