package org.example.project.ui.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import org.example.project.domain.model.AppError
import org.example.project.domain.model.AppResult
import org.example.project.domain.model.Recipe
import org.example.project.domain.usecase.GetRecipesPageUseCase

/** Помилка домену, загорнута у виняток, бо LoadResult.Error приймає саме Throwable. */
class AppErrorException(val error: AppError) : Exception(error.name)

/**
 * Джерело сторінок для Paging.
 * Аналогія: офіціант зі шведського столу. Ти не просиш принести весь ресторан одразу,
 * а береш по тарілці: доїв (доскролив) - він несе наступну, поки на кухні щось є.
 *
 * Ключ сторінки (Key) - це offset: скільки рецептів уже пропущено.
 */
class RecipesPagingSource(
    private val getRecipesPage: GetRecipesPageUseCase,
) : PagingSource<Int, Recipe>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Recipe> {
        // params.key == null -> це перше завантаження, починаємо з початку
        val offset = params.key ?: FIRST_OFFSET
        // loadSize: для першого завантаження = initialLoadSize, далі = pageSize
        val limit = params.loadSize

        return when (val result = getRecipesPage(limit = limit, offset = offset)) {
            is AppResult.Success -> {
                val page = result.data
                LoadResult.Page(
                    data = page.items,
                    prevKey = null, // список гортаємо лише вниз, від першої сторінки
                    // більше даних немає -> null, і Paging перестане просити наступні сторінки
                    nextKey = if (page.hasMore) offset + page.items.size else null,
                )
            }
            is AppResult.Error -> LoadResult.Error(AppErrorException(result.error))
        }
    }

    /**
     * З якого ключа почати після invalidate()/refresh().
     * null = з першої сторінки: саме цього ми хочемо від кнопки "Оновити".
     */
    override fun getRefreshKey(state: PagingState<Int, Recipe>): Int? = null

    private companion object {
        const val FIRST_OFFSET = 0
    }
}
