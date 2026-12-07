package org.example.project.di

import org.example.project.data.local.FridgeQuestDatabase
import org.example.project.data.local.RoomSavedRecipesRepository
import org.example.project.domain.repository.SavedRecipesRepository
import org.koin.dsl.module

/**
 * Спільне для Android і Desktop: DAO і репозиторій на Room.
 * Саму базу (single!) створює platformModule кожної платформи - лише там відомо, де лежить файл.
 */
val roomModule = module {
    single { get<FridgeQuestDatabase>().recipeDao() }
    single { get<FridgeQuestDatabase>().recipeStatsDao() }
    single { get<FridgeQuestDatabase>().ingredientDao() }
    single<SavedRecipesRepository> {
        RoomSavedRecipesRepository(
            database = get(),
            recipeDao = get(),
            statsDao = get(),
            ingredientDao = get(),
        )
    }
}
