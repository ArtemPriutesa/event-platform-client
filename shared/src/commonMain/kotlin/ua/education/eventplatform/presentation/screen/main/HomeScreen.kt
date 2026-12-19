package ua.education.eventplatform.presentation.screen.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowSizeClass
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneAttributeCard
import ua.education.eventplatform.presentation.components.NocturneCircleIconButton
import ua.education.eventplatform.presentation.components.NocturneFilterChip
import ua.education.eventplatform.presentation.components.NocturneHeroBackdrop
import ua.education.eventplatform.presentation.components.NocturneMonoPricePill
import ua.education.eventplatform.presentation.components.NocturneStatusPill
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.components.NocturneTagChip
import ua.education.eventplatform.presentation.components.categoryAccentColor
import ua.education.eventplatform.presentation.components.eventStatusLabel
import ua.education.eventplatform.presentation.components.eventStatusTone
import ua.education.eventplatform.presentation.theme.AppTheme
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@Composable
fun HomeScreen(
    accessProfile: UserAccessProfile,
    onEventClick: (Long) -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onCreateEventClick: () -> Unit,
    onRequireAuth: (String) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val events = viewModel.eventsFlow.collectAsLazyPagingItems()

    HomeScreenContent(
        uiState = uiState,
        events = events,
        canCreateEvent = accessProfile.canCreateEvent,
        onSelectCategory = viewModel::selectCategory,
        onOpenCategoryEvents = onCategoryClick,
        onSelectEvent = viewModel::selectEvent,
        onToggleSaveEvent = { event ->
            if (accessProfile.canUseLocalStorage) {
                viewModel.toggleSaveTicket(event)
            } else {
                onRequireAuth("Увійдіть в акаунт, щоб зберігати події в локальному сховищі")
            }
        },
        onRefreshAll = {
            viewModel.loadCategories()
            events.refresh()
        },
        onOpenFullEventDetails = onEventClick,
        onCreateEventClick = onCreateEventClick
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    events: LazyPagingItems<CatalogEvent>,
    canCreateEvent: Boolean = false,
    onSelectCategory: (Long?) -> Unit,
    onOpenCategoryEvents: (Long, String) -> Unit = { _, _ -> },
    onSelectEvent: (CatalogEvent?) -> Unit,
    onToggleSaveEvent: (CatalogEvent) -> Unit,
    onRefreshAll: () -> Unit,
    onOpenFullEventDetails: (Long) -> Unit,
    onCreateEventClick: () -> Unit,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
) {
    val navigator = rememberListDetailPaneScaffoldNavigator<Long>()
    val coroutineScope = rememberCoroutineScope()
    val windowInfo = rememberAppWindowSizeInfo(windowSizeClass)
    val isExpanded = windowInfo.isExpanded

    // Auto-select the first loaded event on expanded/desktop screens so the right pane is immediately rich
    LaunchedEffect(isExpanded, events.itemCount, uiState.selectedEvent) {
        if (isExpanded && uiState.selectedEvent == null && events.itemCount > 0) {
            events.peek(0)?.let(onSelectEvent)
        }
    }

    val selectedEvent = uiState.selectedEvent
        ?: navigator.currentDestination?.contentKey?.let { keyId ->
            (0 until events.itemCount).firstNotNullOfOrNull { index ->
                events.peek(index)?.takeIf { it.id == keyId }
            }
        }

    ListDetailPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        listPane = {
            AnimatedPane {
                Row(modifier = Modifier.fillMaxSize()) {
                    EventsListPane(
                        uiState = uiState,
                        events = events,
                        selectedEventId = selectedEvent?.id,
                        isExpanded = isExpanded,
                        canCreateEvent = canCreateEvent,
                        onSelectCategory = onSelectCategory,
                        onEventSelected = { event ->
                            onSelectEvent(event)
                            if (isExpanded) {
                                coroutineScope.launch {
                                    navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, event.id)
                                }
                            } else {
                                onOpenFullEventDetails(event.id)
                            }
                        },
                        onToggleSaveEvent = onToggleSaveEvent,
                        onRefreshAll = onRefreshAll,
                        onCreateEventClick = onCreateEventClick,
                        modifier = Modifier.weight(1f)
                    )
                    if (isExpanded) {
                        VerticalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                    }
                }
            }
        },
        detailPane = {
            AnimatedPane {
                EventDetailPane(
                    event = selectedEvent,
                    isSaved = selectedEvent != null && selectedEvent.id in uiState.savedEventIds,
                    showBackButton = navigator.canNavigateBack(),
                    isExpanded = isExpanded,
                    onBackClick = {
                        coroutineScope.launch {
                            navigator.navigateBack()
                        }
                    },
                    onToggleSave = { selectedEvent?.let(onToggleSaveEvent) },
                    onCategoryClick = onOpenCategoryEvents,
                    onOpenFullDetails = onOpenFullEventDetails
                )
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventsListPane(
    uiState: HomeUiState,
    events: LazyPagingItems<CatalogEvent>,
    selectedEventId: Long?,
    isExpanded: Boolean,
    canCreateEvent: Boolean,
    onSelectCategory: (Long?) -> Unit,
    onEventSelected: (CatalogEvent) -> Unit,
    onToggleSaveEvent: (CatalogEvent) -> Unit,
    onRefreshAll: () -> Unit,
    onCreateEventClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = events.loadState.refresh
    val appendState = events.loadState.append
    val scheme = MaterialTheme.colorScheme
    val horizontalPadding = if (isExpanded) 24.dp else 16.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .padding(horizontal = horizontalPadding),
        contentPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Відкривайте події",
                        style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Знаходьте найкращі заходи навколо вас",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NocturneCircleIconButton(
                        icon = Icons.Default.Refresh,
                        contentDescription = "Оновити список",
                        onClick = onRefreshAll
                    )
                    if (canCreateEvent) {
                        if (isExpanded) {
                            Button(
                                onClick = onCreateEventClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.primaryContainer,
                                    contentColor = scheme.onPrimaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Створити",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else {
                            NocturneCircleIconButton(
                                icon = Icons.Default.Add,
                                contentDescription = "Створити подію",
                                onClick = onCreateEventClick,
                                isAccent = true
                            )
                        }
                    }
                }
            }
        }

        if (uiState.categories.isNotEmpty() || uiState.isCategoriesLoading) {
            item(key = "categories") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Категорії",
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface
                    )
                    if (uiState.isCategoriesLoading && uiState.categories.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (isExpanded) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NocturneFilterChip(
                                label = "Усі",
                                selected = uiState.selectedCategoryId == null,
                                onClick = { onSelectCategory(null) }
                            )
                            uiState.categories.forEach { category ->
                                NocturneFilterChip(
                                    label = category.name,
                                    selected = uiState.selectedCategoryId == category.id,
                                    onClick = { onSelectCategory(category.id) }
                                )
                            }
                        }
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item(key = "cat_all") {
                                NocturneFilterChip(
                                    label = "Усі",
                                    selected = uiState.selectedCategoryId == null,
                                    onClick = { onSelectCategory(null) }
                                )
                            }
                            items(
                                items = uiState.categories,
                                key = { it.id }
                            ) { category ->
                                NocturneFilterChip(
                                    label = category.name,
                                    selected = uiState.selectedCategoryId == category.id,
                                    onClick = { onSelectCategory(category.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "section_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Події каталогу",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                if (events.itemCount > 0) {
                    Text(
                        text = "Завантажено: ${events.itemCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }

        when (refreshState) {
            is LoadState.Loading -> {
                item(key = "refresh_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Завантаження подій...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            is LoadState.Error -> {
                item(key = "refresh_error") {
                    PagingErrorCard(
                        message = refreshState.error.message ?: "Не вдалося завантажити події",
                        onRetry = { events.retry() }
                    )
                }
            }

            is LoadState.NotLoading -> {
                if (events.itemCount == 0) {
                    item(key = "empty_state") {
                        NocturneSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    modifier = Modifier.size(36.dp),
                                    tint = scheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Подій поки немає",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = scheme.onSurface
                                )
                                Text(
                                    text = "Спробуйте змінити категорію або оновити список.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(
                                    onClick = { events.refresh() },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, scheme.outlineVariant)
                                ) {
                                    Text("Оновити")
                                }
                            }
                        }
                    }
                }
            }
        }

        items(
            count = events.itemCount,
            key = events.itemKey { it.id }
        ) { index ->
            val event = events[index]
            if (event != null) {
                if (!isExpanded && index == 0) {
                    MobileFeaturedEventCard(
                        event = event,
                        isSaved = event.id in uiState.savedEventIds,
                        onClick = { onEventSelected(event) },
                        onToggleSave = { onToggleSaveEvent(event) }
                    )
                } else {
                    CatalogEventCard(
                        event = event,
                        isSelected = isExpanded && event.id == selectedEventId,
                        isSaved = event.id in uiState.savedEventIds,
                        onClick = { onEventSelected(event) },
                        onToggleSave = { onToggleSaveEvent(event) }
                    )
                }
            }
        }

        when (appendState) {
            is LoadState.Loading -> {
                item(key = "append_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
            }

            is LoadState.Error -> {
                item(key = "append_error") {
                    PagingErrorCard(
                        message = appendState.error.message ?: "Помилка дозавантаження сторінки",
                        onRetry = { events.retry() }
                    )
                }
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun MobileFeaturedEventCard(
    event: CatalogEvent,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors

    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            NocturneHeroBackdrop(
                seed = event.id,
                height = 172.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                if (event.status.isNotBlank()) {
                    NocturneStatusPill(
                        text = eventStatusLabel(event.status),
                        tone = eventStatusTone(event.status),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSave),
                    shape = CircleShape,
                    color = extended.heroScrimBase.copy(alpha = 0.72f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                            tint = if (isSaved) extended.heroAccent else extended.heroOnScrim,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (event.categoryName.isNotBlank()) {
                        Text(
                            text = event.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.heroAccent
                        )
                    }
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = extended.heroOnScrim,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = scheme.onSurfaceVariant
                        )
                        Text(
                            text = formatEventDate(event.startsAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    event.venue?.let { venue ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = scheme.onSurfaceVariant
                            )
                            Text(
                                text = "${venue.name}, ${venue.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                event.venue?.let { venue ->
                    Spacer(modifier = Modifier.width(8.dp))
                    NocturneMonoPricePill(
                        text = "${venue.capacity} місць",
                        highlighted = true
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogEventCard(
    event: CatalogEvent,
    isSelected: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accent = categoryAccentColor(event.categoryName, event.categoryId)

    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        selected = isSelected,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (event.categoryName.isNotBlank()) {
                        Text(
                            text = event.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                    }
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (event.status.isNotBlank()) {
                        NocturneStatusPill(
                            text = eventStatusLabel(event.status),
                            tone = eventStatusTone(event.status)
                        )
                    }
                    IconButton(
                        onClick = onToggleSave,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                            tint = if (isSaved) scheme.primary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Event,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = scheme.onSurfaceVariant
                        )
                        Text(
                            text = formatEventDate(event.startsAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    event.venue?.let { venue ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = scheme.onSurfaceVariant
                            )
                            Text(
                                text = "${venue.name}, ${venue.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                event.venue?.let { venue ->
                    Spacer(modifier = Modifier.width(8.dp))
                    NocturneMonoPricePill(
                        text = "${venue.capacity} місць",
                        highlighted = isSelected
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventDetailPane(
    event: CatalogEvent?,
    isSaved: Boolean,
    showBackButton: Boolean,
    isExpanded: Boolean,
    onBackClick: () -> Unit,
    onToggleSave: () -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onOpenFullDetails: (Long) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors

    if (event == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scheme.surfaceContainerLowest)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = scheme.primary.copy(alpha = 0.7f)
                )
                Text(
                    text = "Оберіть подію зі списку",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Натисніть на будь-яку подію, щоб переглянути детальну інформацію, місце проведення та теги.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.surfaceContainerLowest)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(if (isExpanded) 32.dp else 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (showBackButton) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                NocturneCircleIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад до списку",
                    onClick = onBackClick
                )
                Text(
                    text = "Деталі події",
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface
                )
            }
        }

        // Hero Cover with Nocturne Pulse scrim
        NocturneHeroBackdrop(
            seed = event.id,
            height = if (isExpanded) 260.dp else 200.dp
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (event.categoryName.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onCategoryClick(event.categoryId, event.categoryName) },
                                shape = CircleShape,
                                color = scheme.primary
                            ) {
                                Text(
                                    text = event.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (event.status.isNotBlank()) {
                            NocturneStatusPill(
                                text = eventStatusLabel(event.status),
                                tone = eventStatusTone(event.status)
                            )
                        }
                    }
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = extended.heroOnScrim,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                event.venue?.let { venue ->
                    Spacer(modifier = Modifier.width(12.dp))
                    NocturneMonoPricePill(
                        text = "${venue.capacity} місць",
                        onHero = true
                    )
                }
            }
        }

        // Key Attributes Grid (3 columns on desktop, stacked on mobile)
        if (isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                NocturneAttributeCard(
                    icon = Icons.Default.CalendarMonth,
                    label = "Дата і час",
                    value = formatEventDate(event.startsAt),
                    subtitle = "До ${formatEventDate(event.endsAt)}",
                    accentColor = scheme.primary,
                    modifier = Modifier.weight(1f)
                )
                NocturneAttributeCard(
                    icon = Icons.Default.LocationOn,
                    label = "Локація",
                    value = event.venue?.name ?: "Уточнюється",
                    subtitle = event.venue?.let { "${it.city}, ${it.address}" } ?: "",
                    accentColor = scheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                NocturneAttributeCard(
                    icon = Icons.Default.Groups,
                    label = "Місткість",
                    value = event.venue?.let { "${it.capacity} місць" } ?: "—",
                    subtitle = event.organizerName.ifBlank { "Перевірений організатор" },
                    accentColor = extended.success,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                NocturneAttributeCard(
                    icon = Icons.Default.CalendarMonth,
                    label = "Дата і час",
                    value = formatEventDate(event.startsAt),
                    subtitle = "До ${formatEventDate(event.endsAt)}",
                    accentColor = scheme.primary,
                    modifier = Modifier.fillMaxWidth()
                )
                event.venue?.let { venue ->
                    NocturneAttributeCard(
                        icon = Icons.Default.LocationOn,
                        label = "Локація",
                        value = venue.name,
                        subtitle = "${venue.city}, ${venue.address}",
                        accentColor = scheme.secondary,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Description & Tags
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (!event.description.isNullOrBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Про подію",
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onSurface
                    )
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            if (event.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    event.tags.forEach { tag ->
                        NocturneTagChip(label = "#$tag")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f, fill = false))

        // Bottom Actions
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Організатор: ${event.organizerName.ifBlank { "EventPlatform" }} · Миттєвий QR-квиток",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onToggleSave,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface
                    ),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSaved) "Збережено" else "Зберегти",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Button(
                    onClick = { onOpenFullDetails(event.id) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(
                        text = "Обрати квиток",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun PagingErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = scheme.errorContainer,
        border = BorderStroke(1.dp, scheme.error.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = scheme.onErrorContainer
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Спробувати ще раз")
            }
        }
    }
}

private fun formatEventDate(isoString: String): String {
    return try {
        val datePart = isoString.substringBefore("T")
        val timePart = isoString.substringAfter("T", "").take(5)
        val parts = datePart.split("-")
        if (parts.size == 3) {
            val formattedDate = "${parts[2]}.${parts[1]}.${parts[0]}"
            if (timePart.isNotBlank()) "$formattedDate, $timePart" else formattedDate
        } else {
            isoString
        }
    } catch (_: Exception) {
        isoString
    }
}

private val previewEvents = listOf(
    CatalogEvent(
        id = 1L,
        publicId = "evt-1",
        organizerId = 10L,
        organizerName = "Nocturne Booking",
        categoryId = 1L,
        categoryName = "Концерти",
        title = "Synthwave Night: Київ",
        description = "Нічний лайв-сет у стилі synthwave та melodic techno від чотирьох незалежних артистів.",
        startsAt = "2026-12-14T19:00:00Z",
        endsAt = "2026-12-15T01:00:00Z",
        status = "Published",
        venue = EventVenue("Origin Stage", "вул. Січових Стрільців", "Київ", "Україна", 420),
        tags = listOf("synthwave", "live-electronic", "київ")
    )
)

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    AppTheme(darkTheme = true) {
        val pagingItems = remember { flowOf(PagingData.from(previewEvents)) }.collectAsLazyPagingItems()
        HomeScreenContent(
            uiState = HomeUiState(
                categories = listOf(
                    CatalogCategory(1L, "Концерти"),
                    CatalogCategory(2L, "Технології"),
                    CatalogCategory(3L, "Стендап")
                ),
                selectedEvent = previewEvents.first()
            ),
            events = pagingItems,
            canCreateEvent = true,
            onSelectCategory = {},
            onSelectEvent = {},
            onToggleSaveEvent = {},
            onRefreshAll = {},
            onOpenFullEventDetails = {},
            onCreateEventClick = {}
        )
    }
}
