package org.example.project.data.repository

import com.russhwolf.settings.Settings

/** Запамʼятовує обрану мову інтерфейсу між запусками (null = як у системі). */
class LanguagePreferences(private val settings: Settings) {

    var language: String?
        get() = settings.getStringOrNull(KEY_LANGUAGE)
        set(value) {
            if (value == null) settings.remove(KEY_LANGUAGE) else settings.putString(KEY_LANGUAGE, value)
        }

    private companion object {
        const val KEY_LANGUAGE = "app_language"
    }
}
