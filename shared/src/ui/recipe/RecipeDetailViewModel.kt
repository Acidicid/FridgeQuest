package org.example.project.ui.recipe

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.example.project.core.mvi.MviViewModel
import org.example.project.domain.model.AppResult
import org.example.project.domain.usecase.GetRecipeDetailsUseCase

/**
 * [recipeId] приходить параметром із Koin (parametersOf), бо кожна відкрита
 * панель деталей - окремий рецепт зі своєю ViewModel.
 */
class RecipeDetailViewModel(
    private val recipeId: Int,
    private val getRecipeDetails: GetRecipeDetailsUseCase,
) : MviViewModel<RecipeDetailState, RecipeDetailIntent, RecipeDetailEffect>(RecipeDetailState()) {

    init {
        load()
    }

    override fun onIntent(intent: RecipeDetailIntent) {
        when (intent) {
            RecipeDetailIntent.RetryClicked -> load()
        }
    }

    private fun load() {
        viewModelScope.launch {
            setState { copy(isLoading = true, error = null) }
            when (val result = getRecipeDetails(recipeId)) {
                is AppResult.Success -> setState { copy(isLoading = false, recipe = result.data) }
                is AppResult.Error -> setState { copy(isLoading = false, error = result.error) }
            }
        }
    }
}
