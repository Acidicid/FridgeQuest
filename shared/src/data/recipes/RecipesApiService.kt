package org.example.project.data.recipes

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import org.example.project.data.network.BASE_URL
import org.example.project.data.network.safeRequest
import org.example.project.data.recipes.model.RecipeDto
import org.example.project.data.recipes.model.RecipesPageDto
import org.example.project.domain.model.AppResult

/**
 * Запити до рецептів. Префікс /auth/ у DummyJSON означає "лише з токеном",
 * тож список одразу перевіряє і авторизацію, і авто-оновлення токена з лаби 6.
 */
interface RecipesApiService {
    /** Одна сторінка: [limit] елементів, пропустивши перші [offset]. */
    suspend fun getRecipes(limit: Int, offset: Int): AppResult<RecipesPageDto>
    suspend fun getRecipe(id: Int): AppResult<RecipeDto>
}

class KtorRecipesApiService(private val client: HttpClient) : RecipesApiService {

    override suspend fun getRecipes(limit: Int, offset: Int): AppResult<RecipesPageDto> =
        safeRequest {
            client.get("$BASE_URL$RECIPES_PATH") {
                parameter("limit", limit)
                parameter("skip", offset)
            }
        }

    override suspend fun getRecipe(id: Int): AppResult<RecipeDto> =
        safeRequest { client.get("$BASE_URL$RECIPES_PATH/$id") }

    private companion object {
        const val RECIPES_PATH = "/auth/recipes"
    }
}
