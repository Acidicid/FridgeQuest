package org.example.project.data.local

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/*
 * Схема бази даних (за JSON рецепта з DummyJSON, лаба 8):
 *
 *   recipes (1) ──── (1) recipe_stats      звʼязок 1:1 - калорії й рейтинг рецепта
 *      │
 *      └──── (N) ingredients               звʼязок 1:N - інгредієнти рецепта
 *
 * НАВМИСНО ПРОПУЩЕНО для міграції в лабі 10:
 *   - таблиця кроків приготування (поле `instructions` з JSON);
 *   - колонка `meal_type` (поле `mealType` з JSON).
 */

/** Таблиця recipes: один збережений рецепт. id беремо з сервера, щоб не було дублікатів. */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    val cuisine: String,
    val difficulty: String,
    @ColumnInfo(name = "prep_time_minutes") val prepTimeMinutes: Int,
    @ColumnInfo(name = "cook_time_minutes") val cookTimeMinutes: Int,
    val servings: Int,
    /** Коли збережено (мілісекунди) - щоб показувати свіжі зверху. */
    @ColumnInfo(name = "saved_at") val savedAt: Long,
)

/** Таблиця recipe_stats: 1:1 до recipes (первинний ключ = зовнішній ключ на рецепт). */
@Entity(
    tableName = "recipe_stats",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE, // видалили рецепт -> зникла і його статистика
        ),
    ],
)
data class RecipeStatsEntity(
    @PrimaryKey @ColumnInfo(name = "recipe_id") val recipeId: Int,
    @ColumnInfo(name = "calories_per_serving") val caloriesPerServing: Int,
    val rating: Double,
)

/** Таблиця ingredients: 1:N до recipes (багато інгредієнтів на один рецепт). */
@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE, // видалили рецепт -> зникли і його інгредієнти
        ),
    ],
    indices = [Index("recipe_id")], // швидкий пошук інгредієнтів рецепта
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "recipe_id") val recipeId: Int,
    /** Порядок у списку (у SQL рядки не мають гарантованого порядку). */
    val position: Int,
    val name: String,
)
