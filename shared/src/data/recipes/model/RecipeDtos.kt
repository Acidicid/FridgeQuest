package org.example.project.data.recipes.model

import kotlinx.serialization.Serializable
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.RecipesPage

/** Відповідь GET /auth/recipes?limit=&skip= : елементи + total, за яким видно, чи є ще дані. */
@Serializable
data class RecipesPageDto(
    val recipes: List<RecipeDto> = emptyList(),
    val total: Int = 0,
    val skip: Int = 0,
    val limit: Int = 0,
)

@Serializable
data class RecipeDto(
    val id: Int,
    val name: String,
    val image: String? = null,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 0,
    val difficulty: String = "",
    val cuisine: String = "",
    val caloriesPerServing: Int = 0,
    val tags: List<String> = emptyList(),
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val mealType: List<String> = emptyList(),
)

fun RecipeDto.toDomain() = Recipe(
    id = id,
    name = name,
    imageUrl = image,
    ingredients = ingredients,
    instructions = instructions,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    difficulty = difficulty,
    cuisine = cuisine,
    caloriesPerServing = caloriesPerServing,
    tags = tags,
    rating = rating,
    mealTypes = mealType,
)

fun RecipesPageDto.toDomain() = RecipesPage(
    items = recipes.map { it.toDomain() },
    offset = skip,
    total = total,
)
