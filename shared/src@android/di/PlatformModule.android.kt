package org.example.project.di

import eu.anifantakis.lib.ksafe.KSafe
import org.example.project.data.local.getDatabaseBuilder
import org.example.project.data.local.getRoomDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {
    // На Android KSafe потрібен Context (ключі шифрування живуть в Android Keystore)
    single { KSafe(androidContext()) }

    // Lab 9: ОДИН екземпляр бази на весь застосунок (single)
    single { getRoomDatabase(getDatabaseBuilder(androidContext())) }
    includes(roomModule)
}
