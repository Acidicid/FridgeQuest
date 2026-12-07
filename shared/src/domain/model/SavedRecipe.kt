package org.example.project.domain.model

/** Рецепт, збережений у локальну базу (те, що показує вкладка "Збережені"). */
data class SavedRecipe(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val cuisine: String,
    val difficulty: String,
    val totalTimeMinutes: Int,
    val servings: Int,
    /** v2 бази: тип страви. Для рецептів, збережених до міграції, - "Other". */
    val mealType: String,
    /** З таблиці recipe_stats (1:1). null - статистики немає. */
    val caloriesPerServing: Int?,
    val rating: Double?,
    /** З таблиці ingredients (1:N), уже в правильному порядку. */
    val ingredients: List<String>,
)
