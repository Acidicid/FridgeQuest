package org.example.project.data.recipes

import org.example.project.data.recipes.model.toDomain
import org.example.project.domain.model.AppResult
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.RecipesPage
import org.example.project.domain.model.map
import org.example.project.domain.repository.RecipesRepository

class RemoteRecipesRepository(
    private val api: RecipesApiService,
) : RecipesRepository {

    override suspend fun getRecipes(limit: Int, offset: Int): AppResult<RecipesPage> =
        api.getRecipes(limit, offset).map { it.toDomain() }

    override suspend fun getRecipe(id: Int): AppResult<Recipe> =
        api.getRecipe(id).map { it.toDomain() }
}
