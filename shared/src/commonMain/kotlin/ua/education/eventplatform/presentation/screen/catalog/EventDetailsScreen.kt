package ua.education.eventplatform.presentation.screen.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.formatMoney
import ua.education.eventplatform.presentation.utils.localizedEventStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    eventId: Long,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onEditEvent: (eventId: Long) -> Unit,
    onBookTickets: (eventId: Long, eventPublicId: String, eventTitle: String) -> Unit = { _, _, _ -> },
    onOpenReviews: (eventPublicId: String, eventTitle: String) -> Unit = { _, _ -> },
    onManageTicketTypes: (eventPublicId: String, eventTitle: String) -> Unit = { _, _ -> },
    onCategoryClick: (categoryId: Long, categoryName: String) -> Unit = { _, _ -> },
    viewModel: EventDetailsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(eventId, accessProfile.isAuthenticated) {
        viewModel.load(eventId, accessProfile)
    }

    val currentEvent = state.event
    val canManageThisEvent = currentEvent != null && accessProfile.canManageEvent(currentEvent.organizerId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentEvent?.title ?: "Деталі події", fontWeight = FontWeight.Bold, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    currentEvent?.let { event ->
                        val isSaved = event.id in state.savedEventIds
                        IconButton(onClick = viewModel::toggleSaved) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                                tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (canManageThisEvent) {
                        IconButton(onClick = { onEditEvent(eventId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редагувати подію")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            if (currentEvent != null && accessProfile.canBookTickets) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val minType = state.minTicketPrice
                            Text(
                                text = if (minType != null) "Від ${formatMoney(minType.price, minType.currency)}" else "Квитки",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (state.ticketTypes.isEmpty()) "Перевірити доступність" else "Доступно типів: ${state.ticketTypes.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            onClick = { onBookTickets(currentEvent.id, currentEvent.publicId, currentEvent.title) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Забронювати", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            currentEvent == null -> Box(
                Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.error ?: "Подію не знайдено.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = { viewModel.load(eventId, accessProfile) }) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Спробувати ще раз")
                    }
                }
            }

            else -> EventDetailsContent(
                event = currentEvent,
                ticketTypes = state.ticketTypes,
                reviewsCount = state.reviews.size,
                averageRating = state.averageRating,
                accessProfile = accessProfile,
                canManageThisEvent = canManageThisEvent,
                onCategoryClick = { onCategoryClick(currentEvent.categoryId, currentEvent.categoryName) },
                onOpenReviews = { onOpenReviews(currentEvent.publicId, currentEvent.title) },
                onManageTicketTypes = { onManageTicketTypes(currentEvent.publicId, currentEvent.title) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventDetailsContent(
    event: CatalogEvent,
    ticketTypes: List<EventTicketType>,
    reviewsCount: Int,
    averageRating: Double?,
    accessProfile: UserAccessProfile,
    canManageThisEvent: Boolean,
    onCategoryClick: () -> Unit,
    onOpenReviews: () -> Unit,
    onManageTicketTypes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(event.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = onCategoryClick,
                label = { Text(event.categoryName.ifBlank { "Категорія" }) }
            )
            AssistChip(
                onClick = {},
                label = { Text(localizedEventStatus(event.status)) }
            )
            if (averageRating != null) {
                val rounded = ((averageRating * 10).toInt() / 10.0)
                AssistChip(
                    onClick = onOpenReviews,
                    leadingIcon = {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    },
                    label = { Text("$rounded ($reviewsCount)") }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EventInfoRow(
                    icon = Icons.Default.Event,
                    title = "Дата та час",
                    subtitle = "${formatIsoDateTime(event.startsAt)} — ${formatIsoDateTime(event.endsAt)}"
                )
                EventInfoRow(
                    icon = Icons.Default.LocationOn,
                    title = event.venue?.name ?: "Місце уточнюється",
                    subtitle = listOfNotNull(
                        event.venue?.address,
                        event.venue?.city,
                        event.venue?.country?.takeIf { it.isNotBlank() }
                    ).joinToString(", ")
                )
                EventInfoRow(
                    icon = Icons.Default.Person,
                    title = "Організатор",
                    subtitle = event.organizerName.ifBlank { "ID #${event.organizerId}" }
                )
            }
        }

        if (ticketTypes.isNotEmpty()) {
            Text("Типи квитків", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ticketTypes.forEach { tt ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tt.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Доступно: ${tt.availableQuantity} з ${tt.totalQuantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatMoney(tt.price, tt.currency),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        if (event.tags.isNotEmpty()) {
            Text("Теги події", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                event.tags.forEach { tag ->
                    AssistChip(onClick = {}, label = { Text("#$tag") })
                }
            }
        }

        event.description?.takeIf { it.isNotBlank() }?.let { description ->
            Text("Про подію", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Actions: Reviews & Manage Ticket Types
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (accessProfile.canReadReviews) {
                OutlinedButton(
                    onClick = onOpenReviews,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (reviewsCount > 0) "Відгуки ($reviewsCount)" else "Переглянути відгуки",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (accessProfile.canManageTicketTypes && canManageThisEvent) {
                OutlinedButton(
                    onClick = onManageTicketTypes,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Керувати типами квитків", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EventInfoRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
