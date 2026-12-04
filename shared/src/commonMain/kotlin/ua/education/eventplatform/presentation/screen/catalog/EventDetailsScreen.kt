package ua.education.eventplatform.presentation.screen.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    eventId: Long,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onBookTickets: (eventId: Long, eventPublicId: String, eventTitle: String) -> Unit,
    onViewReviews: (eventPublicId: String, eventTitle: String) -> Unit,
    onAddReview: (eventPublicId: String, eventTitle: String) -> Unit,
    onManageTickets: (eventPublicId: String, eventTitle: String) -> Unit,
    onEditEvent: (eventId: Long) -> Unit
) {
    // Демонстраційні дані, що відповідають контракту EventResponse з EventCatalog.Api
    val eventPublicId = "a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d"
    val eventTitle = "Kyiv Tech Summit 2026"
    val eventCategory = "IT & Технології"
    val organizerName = "Tech Events Ukraine"
    val venueName = "КВЦ Парковий"
    val venueAddress = "Паркова дорога, 16а, Київ"
    val startsAt = "15 Травня 2026, 10:00"
    val endsAt = "16 Травня 2026, 19:00"
    val tags = listOf("AI", "Cloud", "Kotlin", "Microservices", "Architecture")
    val description = "Найбільша технологічна конференція року. Понад 40 спікерів з усього світу, практичні воркшопи, нетворкінг та обговорення інновацій у сфері штучного інтелекту, розподілених систем та хмарних платформ."

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі події", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (accessProfile.canManageEvent()) {
                        IconButton(onClick = { onEditEvent(eventId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редагувати подію")
                        }
                    }
                    if (accessProfile.canManageTicketTypes) {
                        IconButton(onClick = { onManageTickets(eventPublicId, eventTitle) }) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = "Типи квитків")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ціна від",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "850 ₴",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (accessProfile.canBookTickets) {
                        Button(
                            onClick = { onBookTickets(eventId, eventPublicId, eventTitle) },
                            modifier = Modifier.weight(2f).height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.ConfirmationNumber, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Купити квитки", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Банер події
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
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
                Column {
                    AssistChip(
                        onClick = {},
                        label = { Text(eventCategory) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = eventTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            // Інформаційні блоки: Дати, Локація, Організатор
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoRow(
                        icon = Icons.Default.Event,
                        title = "Дата та час",
                        subtitle = "$startsAt — $endsAt"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    InfoRow(
                        icon = Icons.Default.LocationOn,
                        title = venueName,
                        subtitle = venueAddress
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    InfoRow(
                        icon = Icons.Default.Person,
                        title = "Організатор",
                        subtitle = organizerName
                    )
                }
            }

            // Теги
            Text("Теги події", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.take(4).forEach { tag ->
                    SuggestionChip(
                        onClick = {},
                        label = { Text("#$tag") }
                    )
                }
            }

            // Опис події
            Text("Про подію", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
            )

            // Секція відгуків (Reviews Service — reviews.read / reviews.write)
            if (accessProfile.canReadReviews) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("4.8", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(" (24 відгуки)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(onClick = { onViewReviews(eventPublicId, eventTitle) }) {
                                Text("Всі відгуки")
                            }
                        }

                        if (accessProfile.canWriteReviews) {
                            OutlinedButton(
                                onClick = { onAddReview(eventPublicId, eventTitle) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.RateReview, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Написати відгук")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
