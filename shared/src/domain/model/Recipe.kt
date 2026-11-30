package org.example.project.domain.model

data class Recipe(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    val caloriesPerServing: Int,
    val tags: List<String>,
    val rating: Double,
    val mealTypes: List<String>,
) {
    val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes
}

/**
 * Одна сторінка даних. Звичайна модель, без жодних типів бібліотеки Paging:
 * домен не має знати, як саме UI гортає список.
 */
data class RecipesPage(
    val items: List<Recipe>,
    /** Скільки елементів пропущено перед цією сторінкою. */
    val offset: Int,
    /** Скільки всього рецептів на сервері. */
    val total: Int,
) {
    /** Чи є ще дані після цієї сторінки. */
    val hasMore: Boolean get() = items.isNotEmpty() && offset + items.size < total
}
