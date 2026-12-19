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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneFilterChip
import ua.education.eventplatform.presentation.components.NocturneHeroBackdrop
import ua.education.eventplatform.presentation.components.NocturneMonoPricePill
import ua.education.eventplatform.presentation.components.NocturneStatusPill
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.components.NocturneTagChip
import ua.education.eventplatform.presentation.components.categoryAccentColor
import ua.education.eventplatform.presentation.components.eventStatusLabel
import ua.education.eventplatform.presentation.components.eventStatusTone
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

private data class StatusOption(val apiValue: String, val label: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    accessProfile: UserAccessProfile,
    onEventClick: (Long) -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onRequireAuth: (String) -> Unit = {},
    viewModel: SearchViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val windowInfo = rememberAppWindowSizeInfo()
    val scheme = MaterialTheme.colorScheme
    val columns = when {
        windowInfo.isExpanded -> 3
        windowInfo.isMedium -> 2
        else -> 1
    }

    val statusFilters = remember(accessProfile.canManageAnyEvent) {
        buildList {
            add(StatusOption("ALL", "Усі"))
            add(StatusOption("Published", "Опубліковані"))
            if (accessProfile.canManageAnyEvent) {
                add(StatusOption("Draft", "Чернетки"))
            }
            add(StatusOption("Finished", "Завершені"))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1152.dp),
            contentPadding = PaddingValues(
                horizontal = if (windowInfo.isExpanded) 32.dp else 16.dp,
                vertical = if (windowInfo.isExpanded) 32.dp else 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Пошук подій",
                        style = if (windowInfo.isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                        color = scheme.onSurface
                    )
                    Text(
                        text = "Шукайте за назвою, містом, майданчиком або категорією",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                }
            }

            // Elevated Search Input + Filter Panel
            item(key = "search_panel", span = { GridItemSpan(maxLineSpan) }) {
                NocturneSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = scheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Search Input Box
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = scheme.surfaceContainer,
                            border = BorderStroke(1.dp, scheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (state.query.isEmpty()) {
                                        Text(
                                            text = "Назва події, артист або локація...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = scheme.onSurfaceVariant
                                        )
                                    }
                                    BasicTextField(
                                        value = state.query,
                                        onValueChange = viewModel::onQueryChange,
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                                        cursorBrush = SolidColor(scheme.primary),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (state.query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { viewModel.onQueryChange("") },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Очистити пошук",
                                            tint = scheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Status Filter Chips + Result Count
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                statusFilters.forEach { status ->
                                    NocturneFilterChip(
                                        label = status.label,
                                        selected = state.selectedStatus == status.apiValue,
                                        onClick = { viewModel.onStatusChange(status.apiValue) }
                                    )
                                }
                            }
                            Text(
                                text = "Знайдено подій: ${state.results.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                        }

                        // Category Quick Links
                        if (state.categories.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.categories, key = { it.id }) { category ->
                                    NocturneTagChip(
                                        label = category.name,
                                        onClick = { onCategoryClick(category.id, category.name) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.isLoading) {
                item(key = "loading", span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.error != null) {
                item(key = "error", span = { GridItemSpan(maxLineSpan) }) {
                    NocturneSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = scheme.errorContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = state.error.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onErrorContainer
                            )
                            OutlinedButton(
                                onClick = viewModel::retry,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Повторити пошук")
                            }
                        }
                    }
                }
            } else if (state.results.isEmpty()) {
                item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                    NocturneSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Подій за вашим запитом не знайдено.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(state.results, key = { it.id }) { event ->
                    SearchResultCard(
                        event = event,
                        isSaved = event.id in state.savedEventIds,
                        onClick = { onEventClick(event.id) },
                        onToggleSaved = {
                            if (accessProfile.canUseLocalStorage) {
                                viewModel.toggleSaved(event)
                            } else {
                                onRequireAuth("Увійдіть в акаунт, щоб зберігати події в локальному сховищі")
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    event: CatalogEvent,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors
    val accent = categoryAccentColor(event.categoryName, event.categoryId)
    val location = listOfNotNull(event.venue?.name, event.venue?.city).joinToString(" · ")

    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Card Cover Banner
            NocturneHeroBackdrop(
                seed = event.id,
                height = 152.dp,
                modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSaved),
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

                event.venue?.let { venue ->
                    NocturneMonoPricePill(
                        text = "${venue.capacity} місць",
                        onHero = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    )
                }
            }

            // Card Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (event.categoryName.isNotBlank()) {
                        Text(
                            text = event.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val metaLine = listOf(
                        formatIsoDateTime(event.startsAt),
                        location.ifBlank { "Місце уточнюється" }
                    ).joinToString(" · ")
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NocturneStatusPill(
                        text = eventStatusLabel(event.status),
                        tone = eventStatusTone(event.status)
                    )
                    Text(
                        text = "Детальніше",
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.primary
                    )
                }
            }
        }
    }
}
