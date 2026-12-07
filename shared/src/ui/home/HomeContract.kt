package org.example.project.ui.home

import org.example.project.domain.model.AppError
import org.example.project.domain.model.Recipe
import org.example.project.domain.model.User

/** Стан "шапки" головного екрана. Сам список живе окремо, у потоці PagingData. */
data class HomeState(
    val user: User? = null,
    val isLoggingOut: Boolean = false,
)

sealed interface HomeIntent {
    data object LogoutClicked : HomeIntent
    /** Lab 9: сердечко на картці - зберегти в базу / прибрати з бази. */
    data class ToggleSaveClicked(val recipe: Recipe) : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToAuth : HomeEffect
    data class ShowError(val error: AppError) : HomeEffect
}
