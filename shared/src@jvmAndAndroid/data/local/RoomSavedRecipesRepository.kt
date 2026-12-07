package org.example.project.data.local

import androidx.room3.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.SavedRecipe
import org.example.project.domain.repository.SavedRecipesRepository

/** Реалізація сховища на Room (Android + Desktop). */
class RoomSavedRecipesRepository(
    private val database: FridgeQuestDatabase,
    private val recipeDao: RecipeDao,
    private val statsDao: RecipeStatsDao,
    private val ingredientDao: IngredientDao,
) : SavedRecipesRepository {

    override fun observeSavedRecipes(): Flow<List<SavedRecipe>> =
        recipeDao.observeSavedRecipes().map { rows -> rows.map { it.toDomain() } }

    override fun observeSavedIds(): Flow<Set<Int>> =
        recipeDao.observeSavedIds().map { it.toSet() }

    /**
     * Зберегти рецепт у три таблиці однією транзакцією:
     * або записалось усе, або нічого (не буде рецепта без інгредієнтів).
     */
    override suspend fun save(recipe: Recipe) {
        database.withWriteTransaction {
            recipeDao.upsert(recipe.toEntity(savedAt = System.currentTimeMillis()))
            statsDao.upsert(
                RecipeStatsEntity(
                    recipeId = recipe.id,
                    caloriesPerServing = recipe.caloriesPerServing,
                    rating = recipe.rating,
                )
            )
            ingredientDao.deleteByRecipeId(recipe.id) // на випадок повторного збереження
            ingredientDao.insertAll(
                recipe.ingredients.mapIndexed { index, raw ->
                    // v4: те саме правило, що й у MIGRATION_3_4 - старі й нові дані однакові
                    val (name, note) = splitIngredient(raw)
                    IngredientEntity(recipeId = recipe.id, position = index, name = name, note = note)
                }
            )
        }
    }

    /** Статистика й інгредієнти видаляться самі (ForeignKey ... onDelete = CASCADE). */
    override suspend fun remove(recipeId: Int) {
        recipeDao.deleteById(recipeId)
    }
}

private fun Recipe.toEntity(savedAt: Long) = RecipeEntity(
    id = id,
    name = name,
    imageUrl = imageUrl,
    cuisine = cuisine,
    difficulty = difficulty,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    mealType = mealTypes.firstOrNull() ?: "Other",
    savedAt = savedAt,
)

private fun SavedRecipeWithDetails.toDomain() = SavedRecipe(
    id = recipe.id,
    name = recipe.name,
    imageUrl = recipe.imageUrl,
    cuisine = recipe.cuisine,
    difficulty = recipe.difficulty,
    totalTimeMinutes = recipe.prepTimeMinutes + recipe.cookTimeMinutes,
    servings = recipe.servings,
    mealType = recipe.mealType,
    caloriesPerServing = stats?.caloriesPerServing,
    rating = stats?.rating,
    ingredients = ingredients.sortedBy { it.position }.map { it.displayText() },
)
