package ua.education.eventplatform.presentation.screen.booking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

sealed interface ValidationResult {
    data object None : ValidationResult
    data class Success(val ticketId: String) : ValidationResult
    data class AlreadyUsed(val ticketId: String) : ValidationResult
    data class NotFound(val ticketId: String) : ValidationResult
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketScannerScreen(
    onBackClick: () -> Unit
) {
    var ticketInput by remember { mutableStateOf("tkt-001-9876-uuid") }
    var validationResult by remember { mutableStateOf<ValidationResult>(ValidationResult.None) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сканер квитків (Контроль входу)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Візуальний сканер / камера
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Сканер",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Наведіть камеру на QR-код квитка", style = MaterialTheme.typography.bodyMedium)
                    Text("або введіть PublicId вручну нижче", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text("Ручна валідація (POST /api/tickets/{publicId}/use)", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(
                value = ticketInput,
                onValueChange = { ticketInput = it },
                label = { Text("ID квитка (Guid / String)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        // Емулюємо успішне погашення (204 No Content)
                        validationResult = ValidationResult.Success(ticketInput)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Валідувати")
                }

                OutlinedButton(
                    onClick = {
                        // Емулюємо 409 Conflict
                        validationResult = ValidationResult.AlreadyUsed(ticketInput)
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Тест 409 (Used)")
                }
            }

            // Результат валідації
            when (val res = validationResult) {
                is ValidationResult.Success -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("✅ Квиток дійсний! Вхід дозволено.", fontWeight = FontWeight.Bold)
                                Text("ID: ${res.ticketId} — Погашено в системі", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                is ValidationResult.AlreadyUsed -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("⚠️ Увага: Квиток уже був використаний!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                Text("HTTP 409 Conflict — Повторний прохід заборонено", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                is ValidationResult.NotFound -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("❌ Квиток не знайдено (404 Not Found)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                ValidationResult.None -> Unit
            }
        }
    }
}
