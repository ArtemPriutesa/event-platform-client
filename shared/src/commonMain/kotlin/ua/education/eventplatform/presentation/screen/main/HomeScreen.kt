package ua.education.eventplatform.presentation.screen.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class HomeEventCard(
    val id: Long,
    val title: String,
    val category: String,
    val date: String,
    val location: String,
    val price: String
)

data class CategoryChipData(
    val id: Long,
    val name: String
)

@Composable
fun HomeScreen(
    onEventClick: (Long) -> Unit,
    onCategoryClick: (Long, String) -> Unit,
    onCreateEventClick: () -> Unit
) {
    val categories = listOf(
        CategoryChipData(1L, "IT & Технології"),
        CategoryChipData(2L, "Концерти & Музика"),
        CategoryChipData(3L, "Бізнес & Стартапи"),
        CategoryChipData(4L, "Спорт & Фітнес"),
        CategoryChipData(5L, "Мистецтво")
    )

    val featuredEvents = listOf(
        HomeEventCard(1L, "Kyiv Tech Summit 2026", "IT", "15 Травня, 10:00", "КВЦ Парковий, Київ", "від 850 ₴"),
        HomeEventCard(2L, "Океан Ельзи: Світовий тур", "Концерти", "28 Травня, 19:00", "НСК Олімпійський, Київ", "від 1200 ₴"),
        HomeEventCard(3L, "Startup Pitch Night Kyiv", "Бізнес", "02 Червня, 18:30", "UNIT.City, Київ", "Безкоштовно"),
        HomeEventCard(4L, "Lviv Craft Beer & Food Fest", "Фестивалі", "12 Червня, 12:00", "!FESTrepublic, Львів", "від 250 ₴")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Відкривайте події 🎉",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Знаходьте найкращі заходи навколо вас",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalIconButton(onClick = onCreateEventClick) {
                    Icon(Icons.Default.Add, contentDescription = "Створити подію")
                }
            }
        }

        // Категорії (GET /api/categories)
        item {
            Text(
                text = "Категорії (EventCatalog.Api)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = false,
                        onClick = { onCategoryClick(cat.id, cat.name) },
                        label = { Text(cat.name) }
                    )
                }
            }
        }

        // Банер події
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )
                        )
                    )
                    .clickable { onEventClick(1L) }
                    .padding(20.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    AssistChip(
                        onClick = {},
                        label = { Text("Головна подія травня") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kyiv Tech Summit 2026",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("15-16 Травня • КВЦ Парковий", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            Text(
                text = "Популярні події (GET /api/events)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(featuredEvents) { event ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onEventClick(event.id) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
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
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = event.price,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(event.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(event.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
