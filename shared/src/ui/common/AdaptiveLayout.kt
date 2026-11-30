package org.example.project.ui.common

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/** Ширина вікна за брейкпоінтами Material: <600dp, 600-840dp, ≥840dp. */
enum class WidthClass { Compact, Medium, Expanded }

/**
 * Як "розмір одягу" для екрана: S / M / L.
 * Ми не питаємо "це телефон чи планшет?", а дивимось, скільки реально є місця.
 * Тому той самий код правильно відпрацює і на телефоні в ландшафті, і на розтягнутому вікні десктопа.
 */
data class AdaptiveLayout(
    val width: WidthClass,
    /** Вікно низьке (<480dp): типово телефон, повернутий горизонтально. */
    val isShort: Boolean,
) {
    /** Поділити екран на дві панелі: широке вікно або телефон у ландшафті. */
    val useTwoPanes: Boolean
        get() = width == WidthClass.Expanded || (width == WidthClass.Medium && isShort)
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun currentAdaptiveLayout(): AdaptiveLayout {
    val sizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val width = when {
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) -> WidthClass.Expanded
        sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) -> WidthClass.Medium
        else -> WidthClass.Compact
    }
    val isShort = !sizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
    return AdaptiveLayout(width = width, isShort = isShort)
}
