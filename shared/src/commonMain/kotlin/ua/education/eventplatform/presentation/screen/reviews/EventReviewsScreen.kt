package ua.education.eventplatform.presentation.screen.reviews

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class ReviewItemUi(
    val id: String,
    val author: String,
    val rating: Int,
    val text: String,
    val date: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventReviewsScreen(
    eventPublicId: String,
    eventTitle: String,
    onBackClick: () -> Unit,
    onAddReviewClick: (eventPublicId: String, eventTitle: String) -> Unit
) {
    val sampleReviews = listOf(
        ReviewItemUi("rev-1", "Максим Шевченко", 5, "Неймовірна атмосфера та сильні доповіді! Особливо сподобався воркшоп з мікросервісів.", "Вчора"),
        ReviewItemUi("rev-2", "Ірина Коваль", 5, "Організація на вищому рівні. Зручна локація, таймінг дотримано ідеально.", "3 дні тому"),
        ReviewItemUi("rev-3", "Тарас Бойко", 4, "Загалом супер, але черги до кави на ранковій реєстрації були завеликі.", "5 днів тому")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Відгуки", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAddReviewClick(eventPublicId, eventTitle) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Написати відгук") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(eventTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                // Середній рейтинг
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("4.8", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Row {
                                repeat(5) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text("Середній рейтинг", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column {
                            Text("Всього відгуків: 24", fontWeight = FontWeight.SemiBold)
                            Text("95% рекомендують подію", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(sampleReviews) { review ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(review.author, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(review.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row {
                            repeat(review.rating) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(review.text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
