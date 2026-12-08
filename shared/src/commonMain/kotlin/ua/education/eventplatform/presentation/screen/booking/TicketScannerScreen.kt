package ua.education.eventplatform.presentation.screen.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.TicketValidationOutcome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketScannerScreen(
    onBackClick: () -> Unit,
    viewModel: TicketScannerViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Сканер контролю квитків", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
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
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Перевірка та погашення квитка",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Введіть або вставте UUID квитка (POST /api/tickets/{publicId}/use), щоб перевірити дійсність і зафіксувати прохід.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = state.ticketCodeInput,
                onValueChange = viewModel::onCodeChange,
                label = { Text("Public ID квитка (UUID)") },
                placeholder = { Text("550e8400-e29b-41d4-a716-446655440000") },
                trailingIcon = {
                    if (state.ticketCodeInput.isNotEmpty()) {
                        IconButton(onClick = viewModel::clearInput) {
                            Icon(Icons.Default.Clear, contentDescription = "Очистити")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = viewModel::validate,
                enabled = state.ticketCodeInput.isNotBlank() && !state.isValidating,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isValidating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Перевірити та погасити квиток", fontWeight = FontWeight.Bold)
                }
            }

            state.lastOutcome?.let { outcome ->
                ValidationOutcomeCard(outcome = outcome)
            }

            if (state.history.isNotEmpty()) {
                Text(
                    text = "Історія перевірок (${state.history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                state.history.forEach { item ->
                    ValidationOutcomeRow(item)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ValidationOutcomeCard(outcome: TicketValidationOutcome) {
    val (container, icon, iconTint, title, subtitle) = when (outcome) {
        is TicketValidationOutcome.Validated -> OutcomeDisplay(
            container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            icon = Icons.Default.CheckCircle,
            tint = MaterialTheme.colorScheme.primary,
            title = "Квиток дійсний! Вхід дозволено.",
            subtitle = "ID: ${outcome.ticketPublicId} — успішно погашено (204 No Content)."
        )
        is TicketValidationOutcome.AlreadyUsed -> OutcomeDisplay(
            container = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
            icon = Icons.Default.Warning,
            tint = MaterialTheme.colorScheme.error,
            title = "Квиток уже використаний або недійсний (409)",
            subtitle = outcome.message
        )
        is TicketValidationOutcome.NotFound -> OutcomeDisplay(
            container = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
            icon = Icons.Default.Error,
            tint = MaterialTheme.colorScheme.error,
            title = "Квиток не знайдено (404)",
            subtitle = outcome.message
        )
        is TicketValidationOutcome.InvalidInput -> OutcomeDisplay(
            container = MaterialTheme.colorScheme.secondaryContainer,
            icon = Icons.Default.Warning,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            title = "Некоректний формат коду",
            subtitle = outcome.message
        )
        is TicketValidationOutcome.Failure -> OutcomeDisplay(
            container = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
            icon = Icons.Default.Error,
            tint = MaterialTheme.colorScheme.error,
            title = "Помилка перевірки",
            subtitle = outcome.message
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = container),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun ValidationOutcomeRow(outcome: TicketValidationOutcome) {
    val (id, statusLabel, isOk) = when (outcome) {
        is TicketValidationOutcome.Validated -> Triple(outcome.ticketPublicId, "Погашено", true)
        is TicketValidationOutcome.AlreadyUsed -> Triple(outcome.ticketPublicId, "Вже використано (409)", false)
        is TicketValidationOutcome.NotFound -> Triple(outcome.ticketPublicId, "Не знайдено (404)", false)
        is TicketValidationOutcome.InvalidInput -> Triple(outcome.ticketPublicId, "Невірний формат", false)
        is TicketValidationOutcome.Failure -> Triple(outcome.ticketPublicId, "Помилка", false)
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = id.take(20) + if (id.length > 20) "..." else "",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isOk) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

private data class OutcomeDisplay(
    val container: androidx.compose.ui.graphics.Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tint: androidx.compose.ui.graphics.Color,
    val title: String,
    val subtitle: String
)
