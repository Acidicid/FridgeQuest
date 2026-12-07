package org.example.project.data.local

import android.content.Context
import androidx.room3.Room
import androidx.room3.RoomDatabase

/** Android: файл бази у приватній папці застосунку (/data/data/<пакет>/databases/). */
fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<FridgeQuestDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath(DATABASE_FILE_NAME)
    return Room.databaseBuilder<FridgeQuestDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
