package org.example.project.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.example.project.resources.Res
import org.example.project.resources.onb_desc_1
import org.example.project.resources.onb_desc_2
import org.example.project.resources.onb_desc_3
import org.example.project.resources.onb_desc_4
import org.example.project.resources.onb_next
import org.example.project.resources.onb_skip
import org.example.project.resources.onb_start
import org.example.project.resources.onb_title_1
import org.example.project.resources.onb_title_2
import org.example.project.resources.onb_title_3
import org.example.project.resources.onb_title_4
import org.example.project.ui.common.AdaptiveLayout
import org.example.project.ui.common.WidthClass
import org.example.project.ui.common.currentAdaptiveLayout
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private data class OnboardingPage(
    val title: StringResource,
    val description: StringResource,
)

private val pages = listOf(
    OnboardingPage(Res.string.onb_title_1, Res.string.onb_desc_1),
    OnboardingPage(Res.string.onb_title_2, Res.string.onb_desc_2),
    OnboardingPage(Res.string.onb_title_3, Res.string.onb_desc_3),
    OnboardingPage(Res.string.onb_title_4, Res.string.onb_desc_4),
)

/** "Розумна" обгортка: бере ViewModel з Koin, слухає ефекти. */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToAuth -> onFinished()
            }
        }
    }

    OnboardingContent(
        state = state,
        onIntent = viewModel::onIntent,
        layout = currentAdaptiveLayout(),
    )
}

/** "Тупий" UI: малює state і віддає назовні intent-и. Розмітка залежить від WindowSizeClass. */
@Composable
private fun OnboardingContent(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    layout: AdaptiveLayout,
) {
    val pagerState = rememberPagerState(initialPage = state.currentPage, pageCount = { pages.size })

    // State -> пейджер: ViewModel сказала "сторінка N" - гортаємо туди
    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }
    // Пейджер -> Intent: користувач свайпнув - повідомляємо ViewModel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { onIntent(OnboardingIntent.PageChanged(it)) }
    }

    val wide = layout.width != WidthClass.Compact
    // На вузькому екрані вистачає 24dp, на широкому даємо більше "повітря"
    val outerPadding = when {
        layout.isShort -> 16.dp
        wide -> 40.dp
        else -> 24.dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding()
            .padding(outerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Кнопка "Пропустити" вгорі справа (на широких екранах вона внизу, поруч із "Далі")
        if (!wide) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                if (!state.isLastPage) {
                    TextButton(onClick = { onIntent(OnboardingIntent.SkipClicked) }) {
                        Text(stringResource(Res.string.onb_skip))
                    }
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                // на планшеті в портреті текст не розтягуємо на всю ширину
                .then(if (wide && !layout.useTwoPanes) Modifier.widthIn(max = 640.dp) else Modifier),
        ) { index ->
            if (layout.useTwoPanes) {
                PageContentHorizontal(number = index + 1, page = pages[index], layout = layout)
            } else {
                PageContentVertical(number = index + 1, page = pages[index], layout = layout)
            }
        }

        Spacer(Modifier.height(if (layout.isShort) 8.dp else 24.dp))

        if (wide) {
            BottomBarWide(state = state, onIntent = onIntent)
        } else {
            BottomBarCompact(state = state, onIntent = onIntent)
        }
    }
}

// ---------------------------------------------------------------------------
// Сторінки
// ---------------------------------------------------------------------------

/** Телефон у портреті / планшет у портреті: ілюстрація зверху, текст під нею. */
@Composable
private fun PageContentVertical(number: Int, page: OnboardingPage, layout: AdaptiveLayout) {
    val illustrationSize = if (layout.width == WidthClass.Compact) 180.dp else 240.dp
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        StepIllustration(number = number, size = illustrationSize)
        Spacer(Modifier.height(40.dp))
        PageTexts(page = page, textAlign = TextAlign.Center, large = layout.width != WidthClass.Compact)
    }
}

/** Широке вікно / телефон у ландшафті: ілюстрація зліва, текст справа. */
@Composable
private fun PageContentHorizontal(number: Int, page: OnboardingPage, layout: AdaptiveLayout) {
    val illustrationSize = when {
        layout.isShort -> 140.dp // низького екрана мало - зменшуємо картинку
        else -> 280.dp
    }
    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            StepIllustration(number = number, size = illustrationSize)
        }
        Spacer(Modifier.width(32.dp))
        Column(
            modifier = Modifier.weight(1f).widthIn(max = 520.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            PageTexts(page = page, textAlign = TextAlign.Start, large = !layout.isShort)
        }
    }
}

/** Проста "ілюстрація": коло з номером кроку квесту. Розмір підлаштовується під екран. */
@Composable
private fun StepIllustration(number: Int, size: Dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.6f)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number.toString(),
                style = if (size >= 200.dp) MaterialTheme.typography.displayLarge else MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSecondary,
            )
        }
    }
}

@Composable
private fun PageTexts(page: OnboardingPage, textAlign: TextAlign, large: Boolean) {
    Text(
        text = stringResource(page.title),
        style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary,
        textAlign = textAlign,
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = stringResource(page.description),
        style = if (large) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
        modifier = Modifier.fillMaxWidth(),
    )
}

// ---------------------------------------------------------------------------
// Нижня панель
// ---------------------------------------------------------------------------

/** Телефон: крапки, під ними кнопка на всю ширину. */
@Composable
private fun BottomBarCompact(state: OnboardingState, onIntent: (OnboardingIntent) -> Unit) {
    PageDots(count = pages.size, current = state.currentPage, modifier = Modifier.fillMaxWidth())
    Spacer(Modifier.height(24.dp))
    NextButton(state = state, onIntent = onIntent, modifier = Modifier.fillMaxWidth().height(56.dp))
}

/** Широкий екран: кнопка на всю ширину виглядала б як смуга, тому все в один рядок. */
@Composable
private fun BottomBarWide(state: OnboardingState, onIntent: (OnboardingIntent) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageDots(count = pages.size, current = state.currentPage)
        Spacer(Modifier.weight(1f))
        if (!state.isLastPage) {
            TextButton(onClick = { onIntent(OnboardingIntent.SkipClicked) }) {
                Text(stringResource(Res.string.onb_skip))
            }
            Spacer(Modifier.width(12.dp))
        }
        NextButton(
            state = state,
            onIntent = onIntent,
            modifier = Modifier.widthIn(min = 200.dp).height(52.dp),
        )
    }
}

@Composable
private fun NextButton(state: OnboardingState, onIntent: (OnboardingIntent) -> Unit, modifier: Modifier) {
    Button(
        onClick = { onIntent(OnboardingIntent.NextClicked) },
        enabled = !state.isFinishing,
        modifier = modifier,
    ) {
        Text(stringResource(if (state.isLastPage) Res.string.onb_start else Res.string.onb_next))
    }
}

@Composable
private fun PageDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(count) { i ->
            val selected = i == current
            val width by animateDpAsState(if (selected) 24.dp else 8.dp)
            val color by animateColorAsState(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
