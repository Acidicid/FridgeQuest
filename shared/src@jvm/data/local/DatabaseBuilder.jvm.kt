package org.example.project.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

/** Desktop: файл бази в ~/.fridgequest/ (поруч зі сховищем KSafe), переживає перезапуск. */
fun getDatabaseBuilder(): RoomDatabase.Builder<FridgeQuestDatabase> {
    val dir = File(System.getProperty("user.home"), ".fridgequest").apply { mkdirs() }
    val dbFile = File(dir, DATABASE_FILE_NAME)
    return Room.databaseBuilder<FridgeQuestDatabase>(
        name = dbFile.absolutePath,
    )
}
