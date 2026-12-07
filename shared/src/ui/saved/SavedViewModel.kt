package org.example.project.ui.saved

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.example.project.core.mvi.MviViewModel
import org.example.project.domain.usecase.ObserveSavedRecipesUseCase
import org.example.project.domain.usecase.RemoveSavedRecipeUseCase

class SavedViewModel(
    observeSavedRecipes: ObserveSavedRecipesUseCase,
    private val removeSavedRecipe: RemoveSavedRecipeUseCase,
) : MviViewModel<SavedState, SavedIntent, SavedEffect>(SavedState()) {

    init {
        // Підписка на SQL-запит: щойно таблиця зміниться, сюди прийде новий список
        viewModelScope.launch {
            observeSavedRecipes().collect { list ->
                setState { copy(isLoading = false, recipes = list) }
            }
        }
    }

    override fun onIntent(intent: SavedIntent) {
        when (intent) {
            is SavedIntent.RemoveClicked -> viewModelScope.launch {
                removeSavedRecipe(intent.recipeId)
            }
        }
    }
}
