package ua.education.eventplatform.presentation.screen.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import ua.education.eventplatform.data.utils.onFailure
import ua.education.eventplatform.data.utils.onSuccess
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.EventCatalogRepository
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    eventId: Long,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onEditEvent: (eventId: Long) -> Unit
) {
    val repository: EventCatalogRepository = koinInject()
    val observeSavedEventIds: ObserveSavedEventIdsUseCase = koinInject()
    val toggleSavedTicket: ToggleSavedTicketUseCase = koinInject()
    val savedEventIds by observeSavedEventIds().collectAsState(initial = emptySet())
    val coroutineScope = rememberCoroutineScope()
    var event by remember(eventId) { mutableStateOf<CatalogEvent?>(null) }
    var isLoading by remember(eventId) { mutableStateOf(true) }
    var errorMessage by remember(eventId) { mutableStateOf<String?>(null) }

    LaunchedEffect(eventId) {
        isLoading = true
        repository.getEventById(eventId)
            .onSuccess { event = it }
            .onFailure { errorMessage = it }
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(event?.title ?: "Деталі події", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    event?.let { currentEvent ->
                        val isSaved = currentEvent.id in savedEventIds
                        IconButton(
                            onClick = {
                                coroutineScope.launch { toggleSavedTicket(currentEvent) }
                            }
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                                tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (event != null && accessProfile.canManageEvent()) {
                        IconButton(onClick = { onEditEvent(eventId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редагувати подію")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> Box(
                Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            event == null -> Box(
                Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(errorMessage ?: "Подію не знайдено.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            else -> EventDetailsContent(event = event!!, modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun EventDetailsContent(event: CatalogEvent, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(event.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(event.categoryName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EventInfoRow(Icons.Default.Event, "Дата та час", "${event.startsAt} — ${event.endsAt}")
                EventInfoRow(
                    Icons.Default.LocationOn,
                    event.venue?.name ?: "Місце уточнюється",
                    listOfNotNull(event.venue?.address, event.venue?.city).joinToString(", ")
                )
                EventInfoRow(Icons.Default.Person, "Організатор", event.organizerName)
            }
        }

        if (event.tags.isNotEmpty()) {
            Text("Теги події", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(event.tags.joinToString(" · ") { "#$it" }, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        event.description?.takeIf { it.isNotBlank() }?.let { description ->
            Text("Про подію", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun EventInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (subtitle.isNotBlank()) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
