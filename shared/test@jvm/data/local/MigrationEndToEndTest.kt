package org.example.project.data.local

import androidx.room3.Room
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Lab 10: наскрізний тест міграцій v1 -> v4.
 *
 * Сценарій "користувач оновив застосунок через три версії":
 *   1) створюємо базу ТОЧНО за схемою v1 (SQL беремо з закоміченого 1.json);
 *   2) кладемо туди дані так, як їх записала б лаба 9;
 *   3) відкриваємо базу поточним кодом (v4) - Room сам проганяє 1->2->3->4;
 *   4) перевіряємо, що дані на місці й перетворені правильно.
 */
class MigrationEndToEndTest {

    @Test
    fun `data saved in v1 survives migrations up to v4`() = runBlocking {
        val dbFile = File.createTempFile("fridgequest-migration-test", ".db").apply { delete() }
        try {
            createV1Database(dbFile)

            val db = getRoomDatabase(Room.databaseBuilder<FridgeQuestDatabase>(name = dbFile.absolutePath))
            try {
                val saved = db.recipeDao().observeSavedRecipes().first()
                assertEquals(1, saved.size)
                val row = saved.single()

                // v1 -> v2: стара колонка без значення отримала дефолт
                assertEquals("Other", row.recipe.mealType)
                // v2 -> v3: перейменування не загубило посилання на фото
                assertEquals("https://cdn.dummyjson.com/recipe-images/1.webp", row.recipe.imageUrl)
                // звʼязок 1:1 живий
                assertEquals(300, row.stats?.caloriesPerServing)

                // v3 -> v4: name розрізано на name + note, id та порядок збережені
                val ingredients = row.ingredients.sortedBy { it.position }
                assertEquals(listOf(10L, 11L, 12L), ingredients.map { it.id })
                assertEquals("Pizza dough", ingredients[0].name)
                assertEquals("store-bought", ingredients[0].note)
                assertEquals("Tomato sauce", ingredients[1].name)
                assertNull(ingredients[1].note)
                assertEquals("Mozzarella", ingredients[2].name)
                assertEquals("shredded, low-moisture", ingredients[2].note) // ріжемо лише по ПЕРШІЙ комі
            } finally {
                db.close()
            }

            // версія файлу бази тепер 4
            BundledSQLiteDriver().open(dbFile.absolutePath).use { connection ->
                assertEquals(4L, connection.userVersion())
            }
        } finally {
            dbFile.delete()
        }
    }

    /** Створює файл бази версії 1 зі схеми 1.json і заповнює його тестовими даними. */
    private fun createV1Database(dbFile: File) {
        val schema = Json.parseToJsonElement(findSchema(1).readText()).jsonObject["database"]!!.jsonObject

        BundledSQLiteDriver().open(dbFile.absolutePath).use { connection ->
            for (entity in schema["entities"]!!.jsonArray) {
                val table = entity.jsonObject["tableName"]!!.jsonPrimitive.content
                fun String.forTable() = replace("\${TABLE_NAME}", table)
                connection.execSQL(entity.jsonObject["createSql"]!!.jsonPrimitive.content.forTable())
                entity.jsonObject["indices"]?.jsonArray?.forEach { index ->
                    connection.execSQL(index.jsonObject["createSql"]!!.jsonPrimitive.content.forTable())
                }
            }
            // room_master_table + identity hash v1 - щоб база виглядала як справжня з лаби 9
            schema["setupQueries"]!!.jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }

            connection.execSQL(
                "INSERT INTO recipes (id, name, image_url, cuisine, difficulty, prep_time_minutes, " +
                    "cook_time_minutes, servings, saved_at) VALUES " +
                    "(1, 'Classic Margherita Pizza', 'https://cdn.dummyjson.com/recipe-images/1.webp', " +
                    "'Italian', 'Easy', 20, 15, 4, 1700000000000)"
            )
            connection.execSQL("INSERT INTO recipe_stats (recipe_id, calories_per_serving, rating) VALUES (1, 300, 4.6)")
            connection.execSQL(
                "INSERT INTO ingredients (id, recipe_id, position, name) VALUES " +
                    "(10, 1, 0, 'Pizza dough, store-bought'), " +
                    "(11, 1, 1, 'Tomato sauce'), " +
                    "(12, 1, 2, 'Mozzarella, shredded, low-moisture')"
            )
            connection.execSQL("PRAGMA user_version = 1")
        }
    }

    /** Тест може стартувати з кореня проєкту або з папки shared - шукаємо схему в обох місцях. */
    private fun findSchema(version: Int): File {
        val relative = "schemas/jvm/org.example.project.data.local.FridgeQuestDatabase/$version.json"
        return listOf(File(relative), File("shared/$relative")).firstOrNull { it.exists() }
            ?: error("Не знайдено $relative (working dir: ${File(".").absolutePath})")
    }

    private fun SQLiteConnection.userVersion(): Long =
        prepare("PRAGMA user_version").use { statement ->
            statement.step()
            statement.getLong(0)
        }
}
