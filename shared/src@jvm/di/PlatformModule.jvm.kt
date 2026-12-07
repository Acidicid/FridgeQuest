package org.example.project.di

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeConfig
import java.io.File
import org.example.project.data.local.getDatabaseBuilder
import org.example.project.data.local.getRoomDatabase
import org.koin.dsl.module

actual val platformModule = module {
    // На десктопі даємо окрему папку й простір імен, щоб не перетнутися з іншими застосунками на KSafe
    single {
        KSafe(
            baseDir = File(System.getProperty("user.home"), ".fridgequest"),
            config = KSafeConfig(appNamespace = "org.example.project.fridgequest"),
        )
    }

    // Lab 9: ОДИН екземпляр бази на весь застосунок (single)
    single { getRoomDatabase(getDatabaseBuilder()) }
    includes(roomModule)
}
