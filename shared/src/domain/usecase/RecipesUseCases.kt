package org.example.project.domain.usecase

import org.example.project.domain.model.AppResult
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.RecipesPage
import org.example.project.domain.repository.RecipesRepository

/** Завантажити одну сторінку рецептів. Його викликає PagingSource у шарі представлення. */
class GetRecipesPageUseCase(private val repository: RecipesRepository) {
    suspend operator fun invoke(limit: Int, offset: Int): AppResult<RecipesPage> =
        repository.getRecipes(limit = limit, offset = offset)
}

/** Деталі одного рецепта для панелі "деталі". */
class GetRecipeDetailsUseCase(private val repository: RecipesRepository) {
    suspend operator fun invoke(id: Int): AppResult<Recipe> = repository.getRecipe(id)
}
