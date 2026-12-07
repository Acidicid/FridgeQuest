package org.example.project.data.local

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.SavedRecipe
import org.example.project.domain.repository.SavedRecipesRepository

/**
 * Web-заміна Room. Room у браузері потребує окремого драйвера на Web Worker (OPFS),
 * а лаба вимагає базу на Android і Desktop. Тому тут - той самий інтерфейс,
 * але дані лежать JSON-рядком у localStorage (через multiplatform-settings).
 */
class SettingsSavedRecipesRepository(private val settings: Settings) : SavedRecipesRepository {

    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(StoredRecipe.serializer())
    private val state = MutableStateFlow(load())

    override fun observeSavedRecipes(): Flow<List<SavedRecipe>> =
        state.map { list -> list.map { it.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Int>> =
        state.map { list -> list.map { it.id }.toSet() }

    override suspend fun save(recipe: Recipe) {
        val item = StoredRecipe(
            id = recipe.id,
            name = recipe.name,
            imageUrl = recipe.imageUrl,
            cuisine = recipe.cuisine,
            difficulty = recipe.difficulty,
            totalTimeMinutes = recipe.totalTimeMinutes,
            servings = recipe.servings,
            mealType = recipe.mealTypes.firstOrNull() ?: "Other",
            caloriesPerServing = recipe.caloriesPerServing,
            rating = recipe.rating,
            ingredients = recipe.ingredients,
        )
        persist(listOf(item) + state.value.filterNot { it.id == recipe.id })
    }

    override suspend fun remove(recipeId: Int) {
        persist(state.value.filterNot { it.id == recipeId })
    }

    private fun load(): List<StoredRecipe> =
        settings.getStringOrNull(KEY)
            ?.let { runCatching { json.decodeFromString(listSerializer, it) }.getOrNull() }
            ?: emptyList()

    private fun persist(list: List<StoredRecipe>) {
        settings.putString(KEY, json.encodeToString(listSerializer, list))
        state.value = list
    }

    @Serializable
    private data class StoredRecipe(
        val id: Int,
        val name: String,
        val imageUrl: String?,
        val cuisine: String,
        val difficulty: String,
        val totalTimeMinutes: Int,
        val servings: Int,
        // значення за замовчуванням - щоб прочитались і старі JSON без цього поля
        val mealType: String = "Other",
        val caloriesPerServing: Int,
        val rating: Double,
        val ingredients: List<String>,
    ) {
        fun toDomain() = SavedRecipe(
            id = id,
            name = name,
            imageUrl = imageUrl,
            cuisine = cuisine,
            difficulty = difficulty,
            totalTimeMinutes = totalTimeMinutes,
            servings = servings,
            mealType = mealType,
            caloriesPerServing = caloriesPerServing,
            rating = rating,
            ingredients = ingredients,
        )
    }

    private companion object {
        const val KEY = "saved_recipes_json"
    }
}
