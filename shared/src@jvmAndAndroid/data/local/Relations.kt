package org.example.project.data.local

import androidx.room3.Embedded
import androidx.room3.Relation

/**
 * 1:1 - рецепт + його статистика.
 * @Embedded кладе всі колонки рецепта "як є", @Relation Room дотягує окремим запитом.
 * (У Room 3 колонки звʼязку задаються масивами: parentColumns / entityColumns.)
 * `?` - бо статистики теоретично може не бути.
 */
data class RecipeWithStats(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val stats: RecipeStatsEntity?,
)

/** 1:N - рецепт + список його інгредієнтів. */
data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val ingredients: List<IngredientEntity>,
)

/** Обидва звʼязки разом - саме це показує вкладка "Збережені". */
data class SavedRecipeWithDetails(
    @Embedded val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val stats: RecipeStatsEntity?,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val ingredients: List<IngredientEntity>,
)
