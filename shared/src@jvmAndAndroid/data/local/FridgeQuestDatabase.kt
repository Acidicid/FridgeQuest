package org.example.project.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.*

/**
 * Сама база. Кожна зміна схеми = нова версія + міграція, інакше старі дані користувача пропадуть.
 * Схема експортується в JSON (shared/schemas/<платформа>/...), її варто комітити.
 */
@Database(
    entities = [RecipeEntity::class, RecipeStatsEntity::class, IngredientEntity::class],
    version = 2,
    autoMigrations = [
        // 1 -> 2: нова колонка recipes.meal_type. Room сам порівнює 1.json і 2.json і пише SQL
        AutoMigration(from = 1, to = 2),
    ],
)
@ConstructedBy(FridgeQuestDatabaseConstructor::class)
abstract class FridgeQuestDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun recipeStatsDao(): RecipeStatsDao
    abstract fun ingredientDao(): IngredientDao
}

/** Реалізацію (actual) для кожної платформи генерує Room під час збірки. */
@Suppress("KotlinNoActualForExpect")
expect object FridgeQuestDatabaseConstructor : RoomDatabaseConstructor<FridgeQuestDatabase> {
    override fun initialize(): FridgeQuestDatabase
}

/**
 * Спільне налаштування бази для Android і Desktop:
 * BundledSQLiteDriver - SQLite, вшитий у застосунок (однакова версія всюди),
 * Dispatchers.IO - запити йдуть у фоновому потоці, UI не підвисає.
 */
fun getRoomDatabase(builder: RoomDatabase.Builder<FridgeQuestDatabase>): FridgeQuestDatabase =
    builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

const val DATABASE_FILE_NAME = "fridgequest.db"
