package org.example.project.ui.common

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.example.project.data.repository.LanguagePreferences
import org.koin.compose.koinInject

/**
 * Мова, яку обрав користувач у застосунку. null = як у системі.
 * Офіційний обхідний шлях Compose Multiplatform для зміни мови "на льоту".
 */
var customAppLocale by mutableStateOf<String?>(null)

expect object LocalAppLocale {
    val current: String
        @Composable get

    @Composable
    infix fun provides(value: String?): ProvidedValue<*>
}

/**
 * Обгортка над усім UI. Коли змінюється мова, key(...) перебудовує вміст,
 * і stringResource(...) перечитує рядки з потрібної папки (values / values-uk).
 */
@Composable
fun AppEnvironment(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppLocale provides customAppLocale) {
        key(customAppLocale) {
            content()
        }
    }
}

/** Кнопка-перемикач: показує мову, на яку перемкнемось (UA <-> EN), і запамʼятовує вибір. */
@Composable
fun LanguageToggle(preferences: LanguagePreferences = koinInject()) {
    val isUkrainian = LocalAppLocale.current.startsWith("uk")
    TextButton(onClick = {
        val next = if (isUkrainian) LANG_EN else LANG_UK
        preferences.language = next
        customAppLocale = next
    }) {
        Text(if (isUkrainian) "EN" else "UA")
    }
}

const val LANG_UK = "uk"
const val LANG_EN = "en"
