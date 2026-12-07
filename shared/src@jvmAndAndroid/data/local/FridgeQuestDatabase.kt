package org.example.project.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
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
    version = 4,
    autoMigrations = [
        // 1 -> 2: нова колонка recipes.meal_type. Room сам порівнює 1.json і 2.json і пише SQL
        AutoMigration(from = 1, to = 2),
        // 2 -> 3: перейменування колонки. Без spec Room не знає: це rename чи delete+add?
        // (помилка збережена в docs/lab10/step2-rename-error-without-spec.png)
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
        // 3 -> 4: НЕ автоміграція - перетворення даних, див. MIGRATION_3_4 у Migrations.kt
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
        .addMigrations(MIGRATION_3_4) // ручні міграції реєструються тут
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

const val DATABASE_FILE_NAME = "fridgequest.db"

/**
 * Підказка для автоміграції 2 -> 3: image_url не видалили, а ПЕРЕЙМЕНУВАЛИ на photo_url.
 * Room згенерує SQL, який переносить старі значення в нову колонку - посилання на фото збережуться.
 */
@RenameColumn(tableName = "recipes", fromColumnName = "image_url", toColumnName = "photo_url")
class Migration2To3 : AutoMigrationSpec
