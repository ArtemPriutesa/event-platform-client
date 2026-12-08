package ua.education.eventplatform.presentation.screen.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.presentation.utils.formatMoney

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTicketTypesScreen(
    eventPublicId: String,
    eventTitle: String,
    onBackClick: () -> Unit,
    viewModel: ManageTicketTypesViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newPrice by remember { mutableStateOf("") }
    var newCurrency by remember { mutableStateOf("UAH") }
    var newQuantity by remember { mutableStateOf("") }

    var editingPriceTarget by remember { mutableStateOf<EventTicketType?>(null) }
    var editPriceInput by remember { mutableStateOf("") }

    LaunchedEffect(eventPublicId) {
        viewModel.load(eventPublicId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Типи квитків", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.load(eventPublicId) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Оновити")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Додати тип") }
            )
        }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(eventTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                state.error?.let { err ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(err, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = viewModel::clearFeedback) { Text("OK") }
                        }
                    }
                }

                state.infoMessage?.let { info ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(info, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.weight(1f))
                            TextButton(onClick = viewModel::clearFeedback) { Text("OK") }
                        }
                    }
                }

                if (state.ticketTypes.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Типи квитків ще не додані. Натисніть «Додати тип», щоб створити перший.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    state.ticketTypes.forEach { type ->
                        val progress = if (type.totalQuantity > 0) {
                            ((type.soldQuantity + type.reservedQuantity).toFloat() / type.totalQuantity).coerceIn(0f, 1f)
                        } else 0f

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = type.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatMoney(type.price, type.currency),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }

                                type.description?.takeIf { it.isNotBlank() }?.let { desc ->
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Text(
                                    text = "Продано: ${type.soldQuantity} • Зарезервовано: ${type.reservedQuantity} • Доступно: ${type.availableQuantity} / ${type.totalQuantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = {
                                        editingPriceTarget = type
                                        editPriceInput = type.price.toString()
                                    },
                                    enabled = !state.isSubmitting,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Змінити ціну")
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(72.dp))
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) showAddDialog = false },
            title = { Text("Новий тип квитка") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Назва * (напр. Standard Pass)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDescription,
                        onValueChange = { newDescription = it },
                        label = { Text("Опис") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newPrice,
                            onValueChange = { newPrice = it },
                            label = { Text("Ціна *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                        OutlinedTextField(
                            value = newCurrency,
                            onValueChange = { newCurrency = it.take(3).uppercase() },
                            label = { Text("Валюта *") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newQuantity,
                        onValueChange = { newQuantity = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Кількість *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.createTicketType(
                            eventPublicId = eventPublicId,
                            eventTitle = eventTitle,
                            name = newName,
                            description = newDescription,
                            priceText = newPrice,
                            currency = newCurrency,
                            totalQuantityText = newQuantity
                        ) {
                            showAddDialog = false
                            newName = ""
                            newDescription = ""
                            newPrice = ""
                            newQuantity = ""
                        }
                    }
                ) {
                    Text(if (state.isSubmitting) "Збереження..." else "Створити")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = { showAddDialog = false }
                ) { Text("Скасувати") }
            }
        )
    }

    editingPriceTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!state.isSubmitting) editingPriceTarget = null },
            title = { Text("Змінити ціну: ${target.name}") },
            text = {
                OutlinedTextField(
                    value = editPriceInput,
                    onValueChange = { editPriceInput = it },
                    label = { Text("Нова ціна (${target.currency})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = {
                        viewModel.updatePrice(eventPublicId, target.id, editPriceInput) {
                            editingPriceTarget = null
                        }
                    }
                ) {
                    Text(if (state.isSubmitting) "Оновлення..." else "Оновити")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.isSubmitting,
                    onClick = { editingPriceTarget = null }
                ) { Text("Скасувати") }
            }
        )
    }
}
