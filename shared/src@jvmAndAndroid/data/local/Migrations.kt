package org.example.project.data.local

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * Ручна міграція 3 -> 4: ПЕРЕТВОРЕННЯ даних, а не лише зміна схеми.
 *
 * Було:  ingredients.name = "Pizza dough, store-bought"
 * Стало: ingredients.name = "Pizza dough", ingredients.note = "store-bought"
 *
 * Автоміграція тут не підходить: Room уміє переносити колонки як є,
 * але не знає, що рядок треба розрізати по комі. Тому SQL пишемо самі.
 *
 * Схема (CREATE TABLE / CREATE INDEX) скопійована з schemas/.../4.json -
 * вона має збігатися з тим, що чекає Room, до символу, інакше при відкритті
 * бази буде "Migration didn't properly handle: ingredients".
 *
 * Класичний рецепт SQLite "перебудувати таблицю":
 *   1) створити нову таблицю з потрібною схемою;
 *   2) INSERT ... SELECT старих рядків із перетворенням;
 *   3) видалити стару таблицю;
 *   4) перейменувати нову на стару назву;
 *   5) відновити індекси.
 * Room виконує міграцію в транзакції: якщо щось впаде - відкотиться все.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // 1) нова таблиця (з 4.json, ${TABLE_NAME} -> _new_ingredients)
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `_new_ingredients` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`recipe_id` INTEGER NOT NULL, " +
                "`position` INTEGER NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`note` TEXT, " +
                "FOREIGN KEY(`recipe_id`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )"
        )

        // 2) переносимо дані. id і recipe_id копіюємо як є -> звʼязки з рецептами не рвуться.
        //    instr(name, ',')  - позиція першої коми (0, якщо коми нема);
        //    substr + trim      - частина до коми / після коми без пробілів;
        //    NULLIF(.., '')     - "Salt," -> note = NULL, а не порожній рядок.
        connection.execSQL(
            """
            INSERT INTO `_new_ingredients` (`id`, `recipe_id`, `position`, `name`, `note`)
            SELECT
                `id`,
                `recipe_id`,
                `position`,
                CASE WHEN instr(`name`, ',') > 0
                     THEN trim(substr(`name`, 1, instr(`name`, ',') - 1))
                     ELSE `name` END,
                CASE WHEN instr(`name`, ',') > 0
                     THEN NULLIF(trim(substr(`name`, instr(`name`, ',') + 1)), '')
                     ELSE NULL END
            FROM `ingredients`
            """.trimIndent()
        )

        // 3) + 4) стару таблицю геть, нову - на її місце
        connection.execSQL("DROP TABLE `ingredients`")
        connection.execSQL("ALTER TABLE `_new_ingredients` RENAME TO `ingredients`")

        // 5) індекс видалився разом зі старою таблицею - створюємо знову (з 4.json)
        connection.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_ingredients_recipe_id` ON `ingredients` (`recipe_id`)"
        )
    }
}

/**
 * Те саме правило в Kotlin - для нових рецептів, які зберігаються вже у v4.
 * "Pizza dough, store-bought" -> ("Pizza dough", "store-bought").
 */
fun splitIngredient(raw: String): Pair<String, String?> {
    val comma = raw.indexOf(',')
    if (comma < 0) return raw.trim() to null
    val name = raw.substring(0, comma).trim()
    val note = raw.substring(comma + 1).trim().ifEmpty { null }
    return name to note
}

/** Назад для UI: ("Pizza dough", "store-bought") -> "Pizza dough, store-bought". */
fun IngredientEntity.displayText(): String = if (note == null) name else "$name, $note"
