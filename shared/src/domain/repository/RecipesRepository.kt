package org.example.project.domain.repository

import org.example.project.domain.model.AppResult
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.RecipesPage

interface RecipesRepository {
    /** Звичайна suspend-функція "дай одну сторінку" - без PagingSource/PagingData. */
    suspend fun getRecipes(limit: Int, offset: Int): AppResult<RecipesPage>

    suspend fun getRecipe(id: Int): AppResult<Recipe>
}
