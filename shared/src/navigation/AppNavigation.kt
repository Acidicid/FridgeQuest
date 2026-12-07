package org.example.project.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.example.project.ui.auth.AuthScreen
import org.example.project.ui.common.WidthClass
import org.example.project.ui.common.currentAdaptiveLayout
import org.example.project.ui.home.HomeScreen
import org.example.project.ui.main.MainEffect
import org.example.project.ui.main.MainViewModel
import org.example.project.ui.onboarding.OnboardingScreen
import org.example.project.ui.recipe.RecipeDetailPlaceholder
import org.example.project.ui.recipe.RecipeDetailScreen
import org.example.project.ui.saved.SavedScreen
import org.example.project.resources.Res
import org.example.project.resources.tab_recipes
import org.example.project.resources.tab_saved
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun AppNavigation(mainViewModel: MainViewModel = koinViewModel()) {
    val state by mainViewModel.state.collectAsStateWithLifecycle()

    // Поки MainViewModel не вирішила, куди йти, показуємо лоадер
    val startRoute = state.startRoute
    if (startRoute == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Стек береться з MainViewModel, тому переживає поворот екрана та зміну мови
    val backStack = mainViewModel.backStack

    // Сесія протухла (не вдалося оновити токен) -> на логін, звідки б ми не були
    LaunchedEffect(mainViewModel) {
        mainViewModel.effects.collect { effect ->
            when (effect) {
                MainEffect.SessionExpired ->
                    if (backStack.lastOrNull() != Route.Auth) backStack.resetTo(Route.Auth)
            }
        }
    }

    /*
     * Список-деталі (List-Detail).
     * Аналогія: поштовий клієнт. На телефоні - або список листів, або відкритий лист.
     * На широкому екрані - список зліва, відкритий лист справа.
     * ListDetailSceneStrategy сам вирішує, скільки панелей влазить (за WindowSizeClass),
     * а ми лише позначаємо екрани як listPane / detailPane.
     */
    val windowAdaptiveInfo = currentWindowAdaptiveInfoV2()
    val directive = remember(windowAdaptiveInfo) {
        calculatePaneScaffoldDirective(windowAdaptiveInfo)
            .copy(horizontalPartitionSpacerSize = 0.dp) // без проміжку між панелями
    }
    val listDetailStrategy = rememberListDetailSceneStrategy<Route>(directive = directive)

    // Дві панелі вміщаються лише на Expanded-ширині; інакше деталі на весь екран і потрібна кнопка "Назад"
    val detailIsFullScreen = currentAdaptiveLayout().width != WidthClass.Expanded
    val selectedRecipeId = (backStack.lastOrNull() as? Route.RecipeDetail)?.recipeId

    /*
     * Нижня навігація (лаба 9): дві вкладки - "Рецепти" (мережа) і "Збережені" (база).
     * Показуємо її лише в "залогіненій" частині: коли корінь стеку - Home або Saved.
     */
    val rootTab = backStack.firstOrNull()
    val showBottomBar = rootTab == Route.Home || rootTab == Route.Saved

    Column(Modifier.fillMaxSize()) {
    Box(
        Modifier
            .weight(1f)
            // нижній системний відступ уже забирає NavigationBar - не дублюємо його в екранах
            .then(if (showBottomBar) Modifier.consumeWindowInsets(WindowInsets.navigationBars) else Modifier)
    ) {
    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        sceneStrategies = listOf(listDetailStrategy),
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<Route>(),
            // кожен екран отримує власний ViewModelStore -> свою ViewModel
            rememberViewModelStoreNavEntryDecorator<Route>(),
        ),
        entryProvider = entryProvider<Route> {
            entry<Route.Onboarding> {
                OnboardingScreen(onFinished = { backStack.resetTo(Route.Auth) })
            }
            entry<Route.Auth> {
                AuthScreen(onLoggedIn = { backStack.resetTo(Route.Home) })
            }
            entry<Route.Home>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = { RecipeDetailPlaceholder() },
                ),
            ) {
                HomeScreen(
                    selectedRecipeId = selectedRecipeId,
                    onRecipeClick = { id -> backStack.openRecipe(id) },
                    onLoggedOut = { backStack.resetTo(Route.Auth) },
                )
            }
            entry<Route.Saved>(
                metadata = ListDetailSceneStrategy.listPane(
                    detailPlaceholder = { RecipeDetailPlaceholder() },
                ),
            ) {
                SavedScreen(
                    selectedRecipeId = selectedRecipeId,
                    onRecipeClick = { id -> backStack.openRecipe(id) },
                )
            }
            entry<Route.RecipeDetail>(
                metadata = ListDetailSceneStrategy.detailPane(),
            ) { route ->
                RecipeDetailScreen(
                    recipeId = route.recipeId,
                    showBack = detailIsFullScreen,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
    }

    if (showBottomBar) {
        NavigationBar {
            NavigationBarItem(
                selected = rootTab == Route.Home,
                onClick = { backStack.switchTab(Route.Home) },
                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                label = { Text(stringResource(Res.string.tab_recipes)) },
            )
            NavigationBarItem(
                selected = rootTab == Route.Saved,
                onClick = { backStack.switchTab(Route.Saved) },
                icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                label = { Text(stringResource(Res.string.tab_saved)) },
            )
        }
    }
    }
}

/**
 * Перемкнути вкладку: стек починається з кореня вкладки.
 * Повторний тап по активній вкладці закриває відкритий рецепт і повертає до її списку.
 */
private fun SnapshotStateList<Route>.switchTab(tab: Route) = resetTo(tab)

/** Замінити весь стек одним екраном, щоб "Назад" не повертав на онбординг/логін. */
private fun SnapshotStateList<Route>.resetTo(route: Route) {
    add(route)
    subList(0, lastIndex).clear()
}

/** Відкрити рецепт. Якщо вже відкрито інший - замінити його, а не складати деталі стопкою. */
private fun SnapshotStateList<Route>.openRecipe(id: Int) {
    val top = lastOrNull()
    if (top is Route.RecipeDetail) {
        if (top.recipeId == id) return
        set(lastIndex, Route.RecipeDetail(id))
    } else {
        add(Route.RecipeDetail(id))
    }
}
