package org.example.project.di

import eu.anifantakis.lib.ksafe.KSafe
import org.example.project.data.local.SettingsSavedRecipesRepository
import org.example.project.domain.repository.SavedRecipesRepository
import org.koin.dsl.module

actual val platformModule = module {
    // У браузері KSafe шифрує через WebCrypto і зберігає в localStorage
    single { KSafe() }

    // Lab 9: у вебі замість Room - сховище через налаштування (той самий інтерфейс)
    single<SavedRecipesRepository> { SettingsSavedRecipesRepository(get()) }
}
