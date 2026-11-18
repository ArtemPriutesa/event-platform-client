package ua.education.eventplatform.presentation.screen.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import eventplatform.shared.generated.resources.Res
import eventplatform.shared.generated.resources.onboarding_back
import eventplatform.shared.generated.resources.onboarding_desc_1
import eventplatform.shared.generated.resources.onboarding_desc_2
import eventplatform.shared.generated.resources.onboarding_desc_3
import eventplatform.shared.generated.resources.onboarding_desc_4
import eventplatform.shared.generated.resources.onboarding_get_started
import eventplatform.shared.generated.resources.onboarding_next
import eventplatform.shared.generated.resources.onboarding_skip
import eventplatform.shared.generated.resources.onboarding_title_1
import eventplatform.shared.generated.resources.onboarding_title_2
import eventplatform.shared.generated.resources.onboarding_title_3
import eventplatform.shared.generated.resources.onboarding_title_4
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.stringResource
import ua.education.eventplatform.presentation.theme.AppTheme
import ua.education.eventplatform.presentation.theme.rememberAppTypography

data class OnboardingPageData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val onColor: Color
)

@Composable
fun OnboardingPagerScreen(
    state: OnboardingState,
    onIntent: (OnboardingIntent) -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
) {
    val typography = rememberAppTypography()
    val pages = listOf(
        OnboardingPageData(
            title = stringResource(Res.string.onboarding_title_1),
            description = stringResource(Res.string.onboarding_desc_1),
            icon = Icons.Default.Bolt,
            color = MaterialTheme.colorScheme.primary,
            onColor = MaterialTheme.colorScheme.onPrimary
        ),
        OnboardingPageData(
            title = stringResource(Res.string.onboarding_title_2),
            description = stringResource(Res.string.onboarding_desc_2),
            icon = Icons.Default.Search,
            color = MaterialTheme.colorScheme.secondary,
            onColor = MaterialTheme.colorScheme.onSecondary
        ),
        OnboardingPageData(
            title = stringResource(Res.string.onboarding_title_3),
            description = stringResource(Res.string.onboarding_desc_3),
            icon = Icons.Default.Favorite,
            color = MaterialTheme.colorScheme.tertiary,
            onColor = MaterialTheme.colorScheme.onTertiary
        ),
        OnboardingPageData(
            title = stringResource(Res.string.onboarding_title_4),
            description = stringResource(Res.string.onboarding_desc_4),
            icon = Icons.Default.Event,
            color = MaterialTheme.colorScheme.primary,
            onColor = MaterialTheme.colorScheme.onPrimary
        )
    )

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages.size })

    LaunchedEffect(state.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(state.currentPage)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page -> onIntent(OnboardingIntent.PageChanged(page)) }
    }

    val isCompactHeight = !windowSizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)
    val isExpanded = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) && !isCompactHeight
    val isMedium = windowSizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) && !isExpanded

    MaterialTheme(typography = typography) {
        when {
            isExpanded -> {
                OnboardingExpandedLayout(
                    pages = pages,
                    currentPage = state.currentPage,
                    pagerState = pagerState,
                    onIntent = onIntent
                )
            }
            isCompactHeight -> {
                OnboardingCompactHeightLayout(
                    pages = pages,
                    currentPage = state.currentPage,
                    pagerState = pagerState,
                    onIntent = onIntent
                )
            }
            else -> {
                OnboardingStandardLayout(
                    pages = pages,
                    currentPage = state.currentPage,
                    pagerState = pagerState,
                    isMedium = isMedium,
                    onIntent = onIntent
                )
            }
        }
    }
}



@Composable
private fun OnboardingExpandedLayout(
    pages: List<OnboardingPageData>,
    currentPage: Int,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onIntent: (OnboardingIntent) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    if (currentPage > 0) {
                        TextButton(
                            onClick = { onIntent(OnboardingIntent.PreviousPage) },
                            modifier = Modifier.padding(start = 24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(Res.string.onboarding_back))
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = { onIntent(OnboardingIntent.SkipOnboarding) },
                        modifier = Modifier.padding(end = 24.dp)
                    ) {
                        Text(stringResource(Res.string.onboarding_skip))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 48.dp, vertical = 24.dp)
        ) { pageIndex ->
            val page = pages[pageIndex]
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1100.dp),
                horizontalArrangement = Arrangement.spacedBy(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ліва колонка: велика візуальна картка з градієнтом та бейджем
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(32.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(32.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = page.color.copy(alpha = 0.15f),
                            modifier = Modifier.padding(bottom = 32.dp)
                        ) {
                            Text(
                                text = "${pageIndex + 1} / ${pages.size}",
                                color = page.color,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            page.color.copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(1.5.dp, page.color.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = null,
                                tint = page.color,
                                modifier = Modifier.size(88.dp)
                            )
                        }
                    }
                }

                // Права колонка: заголовок, опис, індикатор та повнорозмірна кнопка переходу
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .padding(vertical = 24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = page.title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 44.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = page.description,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    PagerDotsIndicator(
                        totalDots = pages.size,
                        selectedIndex = currentPage,
                        accentColor = page.color,
                        defaultColor = MaterialTheme.colorScheme.outlineVariant
                    )

                    Spacer(modifier = Modifier.height(36.dp))

                    Button(
                        onClick = {
                            if (currentPage == pages.lastIndex) {
                                onIntent(OnboardingIntent.CompleteOnboarding)
                            } else {
                                onIntent(OnboardingIntent.NextPage)
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(56.dp)
                            .widthIn(min = 200.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = page.color,
                            contentColor = page.onColor
                        )
                    ) {
                        Text(
                            text = stringResource(
                                if (currentPage == pages.lastIndex) Res.string.onboarding_get_started else Res.string.onboarding_next
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = if (currentPage == pages.lastIndex) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun OnboardingCompactHeightLayout(
    pages: List<OnboardingPageData>,
    currentPage: Int,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onIntent: (OnboardingIntent) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentPage > 0) {
                    IconButton(
                        onClick = { onIntent(OnboardingIntent.PreviousPage) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                } else {
                    Spacer(Modifier.size(36.dp))
                }

                PagerDotsIndicator(
                    totalDots = pages.size,
                    selectedIndex = currentPage,
                    accentColor = pages[currentPage].color,
                    defaultColor = MaterialTheme.colorScheme.outlineVariant
                )

                IconButton(
                    onClick = { onIntent(OnboardingIntent.SkipOnboarding) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) { pageIndex ->
            val page = pages[pageIndex]
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(page.color.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        .border(1.dp, page.color.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = page.icon,
                        contentDescription = null,
                        tint = page.color,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = page.title,
                        fontSize = 20.sp,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = page.description,
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledIconButton(
                    onClick = {
                        if (currentPage == pages.lastIndex) {
                            onIntent(OnboardingIntent.CompleteOnboarding)
                        } else {
                            onIntent(OnboardingIntent.NextPage)
                        }
                    },
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = page.color,
                        contentColor = page.onColor
                    )
                ) {
                    Icon(
                        imageVector = if (currentPage == pages.size - 1) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun OnboardingStandardLayout(
    pages: List<OnboardingPageData>,
    currentPage: Int,
    pagerState: androidx.compose.foundation.pager.PagerState,
    isMedium: Boolean,
    onIntent: (OnboardingIntent) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    if (currentPage > 0) {
                        IconButton(
                            onClick = { onIntent(OnboardingIntent.PreviousPage) },
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onIntent(OnboardingIntent.SkipOnboarding) },
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = if (isMedium) 32.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PagerDotsIndicator(
                    totalDots = pages.size,
                    selectedIndex = currentPage,
                    accentColor = pages[currentPage].color,
                    defaultColor = MaterialTheme.colorScheme.outlineVariant
                )

                Spacer(modifier = Modifier.height(if (isMedium) 36.dp else 28.dp))

                FilledIconButton(
                    onClick = {
                        if (currentPage == pages.lastIndex) {
                            onIntent(OnboardingIntent.CompleteOnboarding)
                        } else {
                            onIntent(OnboardingIntent.NextPage)
                        }
                    },
                    modifier = Modifier.size(if (isMedium) 72.dp else 64.dp),
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = pages[currentPage].color,
                        contentColor = pages[currentPage].onColor
                    )
                ) {
                    Icon(
                        imageVector = if (currentPage == pages.size - 1) {
                            Icons.Default.Check
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = null,
                        modifier = Modifier.size(if (isMedium) 32.dp else 28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { pageIndex ->
            val page = pages[pageIndex]
            OnboardingCard(
                page = page,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                borderColor = MaterialTheme.colorScheme.outlineVariant,
                maxWidth = if (isMedium) 540.dp else 420.dp
            )
        }
    }
}

@Composable
fun OnboardingCard(
    page: OnboardingPageData,
    containerColor: Color,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    maxWidth: androidx.compose.ui.unit.Dp = 420.dp
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(containerColor)
                .border(1.dp, borderColor, RoundedCornerShape(32.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                page.color.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )
                    .border(1.dp, page.color.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = page.icon,
                    contentDescription = null,
                    tint = page.color,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = page.title,
                fontSize = 28.sp,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = page.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PagerDotsIndicator(
    totalDots: Int,
    selectedIndex: Int,
    accentColor: Color,
    defaultColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalDots) { index ->
            val isSelected = index == selectedIndex
            val width by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                animationSpec = tween(durationMillis = 300)
            )
            val color by animateColorAsState(
                targetValue = if (isSelected) accentColor else defaultColor,
                animationSpec = tween(durationMillis = 300)
            )

            Box(
                modifier = Modifier
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Preview
@Composable
fun OnboardingPagerScreenPreview() {
    AppTheme {
        OnboardingPagerScreen(state = OnboardingState(), onIntent = {})
    }
}
