package ua.education.eventplatform.presentation.screen.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class TicketTypeItem(
    val id: Long,
    val name: String,
    val description: String,
    val price: Double,
    val availableQuantity: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookTicketsScreen(
    eventId: Long,
    eventPublicId: String,
    eventTitle: String,
    onBackClick: () -> Unit,
    onNavigateToCheckout: (reservationId: Long) -> Unit
) {
    val ticketTypes = remember {
        listOf(
            TicketTypeItem(1L, "Standard Pass", "Доступ до всіх доповідей головної сцени", 850.0, 120),
            TicketTypeItem(2L, "VIP Pass", "Головна сцена + VIP-зона, обід та вечірка зі спікерами", 2200.0, 25),
            TicketTypeItem(3L, "Student / Online", "Онлайн-трансляція та матеріали", 350.0, 80)
        )
    }

    val quantities = remember { mutableStateMapOf<Long, Int>() }
    var contactName by remember { mutableStateOf("Олександр Коваленко") }
    var contactEmail by remember { mutableStateOf("oleksandr@example.com") }
    var notes by remember { mutableStateOf("") }

    val totalPrice = ticketTypes.sumOf { (quantities[it.id] ?: 0) * it.price }
    val totalTickets = ticketTypes.sumOf { quantities[it.id] ?: 0 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Вибір квитків", fontWeight = FontWeight.Bold) },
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
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Разом до сплати:", style = MaterialTheme.typography.labelMedium)
                        Text(
                            text = "${totalPrice.toInt()} ₴",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = {
                            // Емулюємо успішне створення резервації (POST /api/reservations)
                            val simulatedReservationId = 10042L
                            onNavigateToCheckout(simulatedReservationId)
                        },
                        enabled = totalTickets > 0 && contactName.isNotBlank() && contactEmail.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Перейти до чекауту ($totalTickets)", fontWeight = FontWeight.Bold)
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
            Text(
                text = eventTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Доступні типи квитків (Ticketing.Api)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ticketTypes.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${item.price.toInt()} ₴",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Залишилось: ${item.availableQuantity} шт.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Селектор кількості
                        val currentQty = quantities[item.id] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (currentQty > 0) quantities[item.id] = currentQty - 1 },
                                enabled = currentQty > 0
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Зменшити")
                            }
                            Text(
                                text = "$currentQty",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            IconButton(
                                onClick = { quantities[item.id] = currentQty + 1 },
                                enabled = currentQty < item.availableQuantity && currentQty < 10
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Збільшити")
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Контактні дані покупця (ReservationContact)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = contactName,
                onValueChange = { contactName = it },
                label = { Text("Ім'я та прізвище *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = contactEmail,
                onValueChange = { contactEmail = it },
                label = { Text("Електронна пошта *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Примітки до бронювання (необов'язково)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}
