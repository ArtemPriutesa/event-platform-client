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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.theme.AppTheme


@Composable
fun HomeScreen(
    accessProfile: UserAccessProfile,
    onEventClick: (Long) -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onCreateEventClick: () -> Unit,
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
        onToggleSaveEvent = viewModel::toggleSaveTicket,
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
    val isExpanded = rememberAppWindowSizeInfo(windowSizeClass).isExpanded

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
                EventsListPane(
                    uiState = uiState,
                    events = events,
                    selectedEventId = selectedEvent?.id,
                    horizontalPadding = if (isExpanded) 20.dp else 16.dp,
                    canCreateEvent = canCreateEvent,
                    onSelectCategory = onSelectCategory,
                    onEventSelected = { event ->
                        onSelectEvent(event)
                        coroutineScope.launch {
                            navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, event.id)
                        }
                    },
                    onToggleSaveEvent = onToggleSaveEvent,
                    onRefreshAll = onRefreshAll,
                    onCreateEventClick = onCreateEventClick
                )
            }
        },
        detailPane = {
            AnimatedPane {
                EventDetailPane(
                    event = selectedEvent,
                    isSaved = selectedEvent != null && selectedEvent.id in uiState.savedEventIds,
                    showBackButton = navigator.canNavigateBack(),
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

@Composable
private fun EventsListPane(
    uiState: HomeUiState,
    events: LazyPagingItems<CatalogEvent>,
    selectedEventId: Long?,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    canCreateEvent: Boolean,
    onSelectCategory: (Long?) -> Unit,
    onEventSelected: (CatalogEvent) -> Unit,
    onToggleSaveEvent: (CatalogEvent) -> Unit,
    onRefreshAll: () -> Unit,
    onCreateEventClick: () -> Unit
) {
    val refreshState = events.loadState.refresh
    val appendState = events.loadState.append

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Відкривайте події",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Знаходьте найкращі заходи навколо вас",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onRefreshAll) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Оновити список"
                        )
                    }
                    if (canCreateEvent) {
                        FilledTonalIconButton(onClick = onCreateEventClick) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Створити подію"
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
                        fontWeight = FontWeight.Bold
                    )
                    if (uiState.isCategoriesLoading && uiState.categories.isEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item(key = "cat_all") {
                                FilterChip(
                                    selected = uiState.selectedCategoryId == null,
                                    onClick = { onSelectCategory(null) },
                                    label = { Text("Усі") }
                                )
                            }
                            items(
                                items = uiState.categories,
                                key = { it.id }
                            ) { category ->
                                FilterChip(
                                    selected = uiState.selectedCategoryId == category.id,
                                    onClick = { onSelectCategory(category.id) },
                                    label = { Text(category.name) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "section_title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Події каталогу",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (events.itemCount > 0) {
                    Text(
                        text = "Завантажено: ${events.itemCount}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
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
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Подій поки немає",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Спробуйте змінити категорію або оновити список.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(onClick = { events.refresh() }) {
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
                CatalogEventCard(
                    event = event,
                    isSelected = event.id == selectedEventId,
                    isSaved = event.id in uiState.savedEventIds,
                    onClick = { onEventSelected(event) },
                    onToggleSave = { onToggleSaveEvent(event) }
                )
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
private fun CatalogEventCard(
    event: CatalogEvent,
    isSelected: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val border = if (isSelected) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (event.status.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusBadge(status = event.status)
                }
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (event.categoryName.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.categoryName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = formatEventDate(event.startsAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            event.venue?.let { venue ->
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${venue.name}, ${venue.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
    onBackClick: () -> Unit,
    onToggleSave: () -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onOpenFullDetails: (Long) -> Unit
) {
    if (event == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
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
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                )
                Text(
                    text = "Оберіть подію зі списку",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Натисніть на будь-яку подію, щоб переглянути детальну інформацію, місце проведення та теги.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showBackButton) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад до списку"
                    )
                }
                Text(
                    text = "Деталі події",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (event.categoryName.isNotBlank()) {
                        AssistChip(
                            onClick = { onCategoryClick(event.categoryId, event.categoryName) },
                            label = { Text(event.categoryName) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            )
                        )
                    }
                    if (event.status.isNotBlank()) {
                        StatusBadge(status = event.status)
                    }
                }
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailInfoRow(
                    icon = Icons.Default.Event,
                    title = "Дата та час",
                    subtitle = "${formatEventDate(event.startsAt)} — ${formatEventDate(event.endsAt)}"
                )
                event.venue?.let { venue ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    DetailInfoRow(
                        icon = Icons.Default.LocationOn,
                        title = venue.name,
                        subtitle = "${venue.address}, ${venue.city}, ${venue.country}"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    DetailInfoRow(
                        icon = Icons.Default.Groups,
                        title = "Місткість локації",
                        subtitle = "${venue.capacity} місць"
                    )
                }
                if (event.organizerName.isNotBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    DetailInfoRow(
                        icon = Icons.Default.Person,
                        title = "Організатор",
                        subtitle = event.organizerName
                    )
                }
            }
        }

        if (event.tags.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Теги",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    event.tags.forEach { tag ->
                        SuggestionChip(
                            onClick = {},
                            label = { Text("#$tag") }
                        )
                    }
                }
            }
        }

        if (!event.description.isNullOrBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Про подію",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f)
                )
            }
        }

        OutlinedButton(
            onClick = onToggleSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток локально",
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = { onOpenFullDetails(event.id) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Відкрити повну сторінку події", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PagingErrorCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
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
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            Button(onClick = onRetry) {
                Text("Спробувати ще раз")
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DetailInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatEventDate(isoString: String): String {
    return isoString
        .replace('T', ' ')
        .substringBefore('+')
        .substringBefore('Z')
        .take(16)
}

@Preview
@Composable
fun HomeScreenPreview() {
    val sampleEvents = listOf(
        CatalogEvent(
            id = 1L,
            publicId = "a1000000-0000-4000-8000-000000000001",
            organizerId = 1L,
            organizerName = "Demo Events",
            categoryId = 1L,
            categoryName = "Concerts",
            title = "Demo Concert",
            description = "Sample event for the Event Catalog database.",
            startsAt = "2099-06-15T18:00:00+03:00",
            endsAt = "2099-06-15T21:00:00+03:00",
            status = "PUBLISHED",
            venue = EventVenue(
                name = "Central Hall",
                address = "1 Main Street",
                city = "Kyiv",
                country = "Ukraine",
                capacity = 500
            ),
            tags = listOf("Live music")
        )
    )
    val pagingItems = remember { flowOf(PagingData.from(sampleEvents)) }.collectAsLazyPagingItems()
    AppTheme {
        HomeScreenContent(
            uiState = HomeUiState(
                categories = listOf(
                    CatalogCategory(1L, "Concerts"),
                    CatalogCategory(2L, "Conferences")
                ),
                selectedEvent = sampleEvents.first()
            ),
            events = pagingItems,
            onSelectCategory = {},
            onSelectEvent = {},
            onToggleSaveEvent = {},
            onRefreshAll = {},
            onOpenFullEventDetails = {},
            onCreateEventClick = {}
        )
    }
}
