package org.example.project.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import org.example.project.domain.model.AppError
import org.example.project.domain.model.Recipe
import org.example.project.resources.Res
import org.example.project.resources.home_greeting
import org.example.project.resources.home_greeting_anonymous
import org.example.project.resources.home_logout
import org.example.project.resources.recipe_rating
import org.example.project.resources.save_recipe
import org.example.project.resources.unsave_recipe
import org.example.project.resources.recipes_append_error
import org.example.project.resources.recipes_empty
import org.example.project.resources.recipes_meta
import org.example.project.resources.recipes_refresh
import org.example.project.resources.recipes_retry
import org.example.project.resources.recipes_subtitle
import org.example.project.ui.common.LanguageToggle
import org.example.project.ui.common.messageRes
import org.example.project.ui.common.supportsPullToRefresh
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Головний екран = панель "список" у розмітці список-деталі.
 * [selectedRecipeId] - рецепт, відкритий у панелі "деталі" (щоб підсвітити його в списку).
 */
@Composable
fun HomeScreen(
    selectedRecipeId: Int?,
    onRecipeClick: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // PagingData -> LazyPagingItems: обʼєкт, який сам підвантажує сторінки під час скролу
    val recipes = viewModel.recipes.collectAsLazyPagingItems()
    val savedIds by viewModel.savedIds.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToAuth -> onLoggedOut()
                is HomeEffect.ShowError -> scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(getString(effect.error.messageRes()))
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState, Modifier.navigationBarsPadding()) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).safeContentPadding()) {
            HomeHeader(
                state = state,
                onRefresh = { recipes.refresh() },
                onLogout = { viewModel.onIntent(HomeIntent.LogoutClicked) },
            )
            RecipesList(
                recipes = recipes,
                selectedRecipeId = selectedRecipeId,
                onRecipeClick = onRecipeClick,
                savedIds = savedIds,
                onToggleSave = { recipe -> viewModel.onIntent(HomeIntent.ToggleSaveClicked(recipe)) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun HomeHeader(state: HomeState, onRefresh: () -> Unit, onLogout: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            val user = state.user
            Text(
                text = if (user != null) stringResource(Res.string.home_greeting, user.firstName)
                else stringResource(Res.string.home_greeting_anonymous),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.recipes_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // На десктопі/вебі pull-to-refresh мишкою не зробиш, тому є ще й кнопка
        LanguageToggle()
        TextButton(onClick = onRefresh) { Text(stringResource(Res.string.recipes_refresh)) }
        TextButton(onClick = onLogout, enabled = !state.isLoggingOut) {
            Text(stringResource(Res.string.home_logout))
        }
    }
}

@Composable
private fun RecipesList(
    recipes: LazyPagingItems<Recipe>,
    selectedRecipeId: Int?,
    onRecipeClick: (Int) -> Unit,
    savedIds: Set<Int>,
    onToggleSave: (Recipe) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refreshState = recipes.loadState.refresh
    val appendState = recipes.loadState.append
    val listState = rememberLazyListState()

    // Свайп вниз = refresh(): перезавантажити список з першої сторінки (лише на сенсорних екранах)
    RefreshContainer(
        isRefreshing = refreshState is LoadState.Loading && recipes.itemCount > 0,
        onRefresh = { recipes.refresh() },
        modifier = modifier.fillMaxSize(),
    ) {
        when {
            // 1. Перше завантаження - даних ще немає
            refreshState is LoadState.Loading && recipes.itemCount == 0 -> CenteredLoading()

            // 2. Перше завантаження впало - показуємо помилку на весь екран + Retry
            refreshState is LoadState.Error && recipes.itemCount == 0 -> FullScreenError(
                error = refreshState.error.toAppError(),
                onRetry = { recipes.retry() },
            )

            // 3. Сервер повернув порожній список
            refreshState is LoadState.NotLoading && recipes.itemCount == 0 -> CenteredText(
                stringResource(Res.string.recipes_empty)
            )

            else -> LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    count = recipes.itemCount,
                    // стабільні ключі: при довантаженні Compose не перемальовує вже показані картки
                    key = recipes.itemKey { it.id },
                    contentType = recipes.itemContentType { "recipe" },
                ) { index ->
                    // recipes[index] сам дає сигнал "дійшли сюди - вантаж далі"
                    val recipe = recipes[index] ?: return@items
                    RecipeCard(
                        recipe = recipe,
                        selected = recipe.id == selectedRecipeId,
                        onClick = { onRecipeClick(recipe.id) },
                        isSaved = recipe.id in savedIds,
                        onToggleSave = { onToggleSave(recipe) },
                    )
                }

                // Стан довантаження наступної сторінки (append) - внизу списку
                when (appendState) {
                    is LoadState.Loading -> item(key = "append_loading") {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(Modifier.size(32.dp))
                        }
                    }
                    is LoadState.Error -> item(key = "append_error") {
                        AppendError(
                            error = appendState.error.toAppError(),
                            onRetry = { recipes.retry() },
                        )
                    }
                    is LoadState.NotLoading -> Unit
                }
            }
        }
    }
}

/** На Android - PullToRefreshBox, на десктопі/вебі - звичайний Box (там оновлюємо кнопкою). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RefreshContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    if (supportsPullToRefresh) {
        PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = onRefresh, modifier = modifier) { content() }
    } else {
        Box(modifier) { content() }
    }
}

@Composable
private fun RecipeCard(
    recipe: Recipe,
    selected: Boolean,
    onClick: () -> Unit,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f)
        else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = listOf(recipe.cuisine, recipe.difficulty).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(stringResource(Res.string.recipes_meta, recipe.totalTimeMinutes, recipe.servings))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.recipe_rating, recipe.rating.toString()),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            // Lab 9: заповнене сердечко = рецепт у базі, контурне = ні
            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = stringResource(if (isSaved) Res.string.unsave_recipe else Res.string.save_recipe),
                    tint = if (isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Pill(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun CenteredLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
private fun CenteredText(text: String) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FullScreenError(error: AppError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(error.messageRes()),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text(stringResource(Res.string.recipes_retry)) }
    }
}

@Composable
private fun AppendError(error: AppError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.recipes_append_error) + "\n" + stringResource(error.messageRes()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onRetry) { Text(stringResource(Res.string.recipes_retry)) }
    }
}

/** Throwable з LoadState.Error -> наша доменна помилка (для тексту). */
private fun Throwable.toAppError(): AppError = (this as? AppErrorException)?.error ?: AppError.Unknown
