package org.example.project.ui.home

import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.project.core.mvi.MviViewModel
import org.example.project.domain.model.AppResult
import org.example.project.domain.model.Recipe
import org.example.project.domain.usecase.GetCurrentUserUseCase
import org.example.project.domain.usecase.GetRecipesPageUseCase
import org.example.project.domain.usecase.LogoutUseCase
import org.example.project.domain.usecase.ObserveSavedRecipeIdsUseCase
import org.example.project.domain.usecase.ToggleSavedRecipeUseCase

class HomeViewModel(
    private val getCurrentUser: GetCurrentUserUseCase,
    private val logout: LogoutUseCase,
    private val getRecipesPage: GetRecipesPageUseCase,
    observeSavedRecipeIds: ObserveSavedRecipeIdsUseCase,
    private val toggleSavedRecipe: ToggleSavedRecipeUseCase,
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(HomeState()) {

    /**
     * Пагінований список рецептів.
     * cachedIn(viewModelScope) - щоб при повороті екрана чи переході на деталі
     * список не завантажувався заново, а брався з кешу ViewModel.
     */
    val recipes: Flow<PagingData<Recipe>> = Pager(
        config = PagingConfig(
            pageSize = PAGE_SIZE,
            initialLoadSize = PAGE_SIZE * 2, // перший екран заповнюємо з запасом
            prefetchDistance = PAGE_SIZE / 2, // за скільки елементів до кінця просити наступну сторінку
            enablePlaceholders = false,
        ),
        // фабрика: після кожного refresh() Paging створює НОВИЙ PagingSource
        pagingSourceFactory = { RecipesPagingSource(getRecipesPage) },
    ).flow.cachedIn(viewModelScope)

    /**
     * Lab 9: id рецептів, що вже лежать у базі. Підписка на базу, тому сердечко
     * правильне одразу (і після перезапуску, і після видалення на вкладці "Збережені").
     */
    val savedIds: StateFlow<Set<Int>> = observeSavedRecipeIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        loadUser()
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.LogoutClicked -> doLogout()
            is HomeIntent.ToggleSaveClicked -> viewModelScope.launch {
                toggleSavedRecipe(intent.recipe, isSaved = intent.recipe.id in savedIds.value)
            }
        }
    }

    private fun loadUser() {
        viewModelScope.launch {
            when (val result = getCurrentUser()) {
                is AppResult.Success -> setState { copy(user = result.data) }
                is AppResult.Error -> sendEffect(HomeEffect.ShowError(result.error))
            }
        }
    }

    private fun doLogout() {
        if (currentState.isLoggingOut) return
        viewModelScope.launch {
            setState { copy(isLoggingOut = true) }
            logout()
            sendEffect(HomeEffect.NavigateToAuth)
        }
    }

    private companion object {
        const val PAGE_SIZE = 10
    }
}
