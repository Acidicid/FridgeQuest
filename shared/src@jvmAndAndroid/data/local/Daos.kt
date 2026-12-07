package org.example.project.data.local

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/*
 * DAO = "пульт" до таблиці: кожна функція - один SQL-запит.
 * suspend - разова дія (вставити/видалити), Flow - "підписка": список сам оновиться,
 * коли таблиця зміниться (зберегли рецепт -> вкладка "Збережені" одразу його показує).
 */

@Dao
interface RecipeDao {

    /** Вставити або оновити (якщо рецепт з таким id вже є). */
    @Upsert
    suspend fun upsert(recipe: RecipeEntity)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM recipes ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<RecipeEntity>>

    /** Лише id збережених - щоб у мережевому списку показати заповнене/порожнє сердечко. */
    @Query("SELECT id FROM recipes")
    fun observeSavedIds(): Flow<List<Int>>

    /** 1:1 - рецепти разом зі статистикою. @Transaction: кілька запитів як один. */
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY saved_at DESC")
    fun observeRecipesWithStats(): Flow<List<RecipeWithStats>>

    /** 1:N - рецепти разом зі списками інгредієнтів. */
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY saved_at DESC")
    fun observeRecipesWithIngredientsList(): Flow<List<RecipeWithIngredients>>

    /** Обидва звʼязки - для вкладки "Збережені". */
    @Transaction
    @Query("SELECT * FROM recipes ORDER BY saved_at DESC")
    fun observeSavedRecipes(): Flow<List<SavedRecipeWithDetails>>
}

@Dao
interface RecipeStatsDao {

    @Upsert
    suspend fun upsert(stats: RecipeStatsEntity)

    @Update
    suspend fun update(stats: RecipeStatsEntity)

    @Query("DELETE FROM recipe_stats WHERE recipe_id = :recipeId")
    suspend fun deleteByRecipeId(recipeId: Int)

    @Query("SELECT * FROM recipe_stats")
    fun observeAll(): Flow<List<RecipeStatsEntity>>
}

@Dao
interface IngredientDao {

    @Insert
    suspend fun insertAll(ingredients: List<IngredientEntity>)

    @Update
    suspend fun update(ingredient: IngredientEntity)

    @Query("DELETE FROM ingredients WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM ingredients WHERE recipe_id = :recipeId")
    suspend fun deleteByRecipeId(recipeId: Int)

    @Query("SELECT * FROM ingredients ORDER BY recipe_id, position")
    fun observeAll(): Flow<List<IngredientEntity>>
}
