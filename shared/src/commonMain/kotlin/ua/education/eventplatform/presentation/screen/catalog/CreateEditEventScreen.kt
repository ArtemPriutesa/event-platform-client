package ua.education.eventplatform.presentation.screen.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEditEventScreen(
    eventId: Long? = null,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onSavedSuccess: () -> Unit
) {
    val isEditing = eventId != null
    val canDeleteOrManageLifecycle = isEditing && accessProfile.canManageEvent()

    var title by remember { mutableStateOf(if (isEditing) "Kyiv Tech Summit 2026" else "") }
    var description by remember { mutableStateOf(if (isEditing) "Конференція з передових технологій" else "") }
    var venueName by remember { mutableStateOf(if (isEditing) "КВЦ Парковий" else "") }
    var venueAddress by remember { mutableStateOf(if (isEditing) "Паркова дорога, 16а" else "") }
    var venueCity by remember { mutableStateOf(if (isEditing) "Київ" else "") }
    var venueCapacity by remember { mutableStateOf(if (isEditing) "1500" else "500") }
    var startsAt by remember { mutableStateOf(if (isEditing) "2026-05-15T10:00:00Z" else "") }
    var endsAt by remember { mutableStateOf(if (isEditing) "2026-05-16T19:00:00Z" else "") }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Редагувати подію" else "Створити подію", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (canDeleteOrManageLifecycle) {
                        IconButton(onClick = {
                            snackbarMessage = "Подію видалено"
                            onSavedSuccess()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Видалити", tint = MaterialTheme.colorScheme.error)
                        }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Основна інформація (EventCatalog)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Назва події *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Опис події") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = "Локація (Venue)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = venueName,
                onValueChange = { venueName = it },
                label = { Text("Назва локації *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = venueCity,
                    onValueChange = { venueCity = it },
                    label = { Text("Місто *") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = venueCapacity,
                    onValueChange = { venueCapacity = it },
                    label = { Text("Місткість") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = venueAddress,
                onValueChange = { venueAddress = it },
                label = { Text("Адреса локації *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Text(
                text = "Дата та час проведення",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = startsAt,
                onValueChange = { startsAt = it },
                label = { Text("Початок (ISO 8601)") },
                placeholder = { Text("2026-05-15T10:00:00Z") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = endsAt,
                onValueChange = { endsAt = it },
                label = { Text("Завершення (ISO 8601)") },
                placeholder = { Text("2026-05-16T19:00:00Z") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onSavedSuccess,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditing) "Зберегти зміни" else "Створити подію", fontWeight = FontWeight.Bold)
            }

            if (canDeleteOrManageLifecycle) {
                OutlinedButton(
                    onClick = {
                        snackbarMessage = "Подію опубліковано!"
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Publish, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Опублікувати подію (/publish)", fontWeight = FontWeight.Bold)
                }
            }

            snackbarMessage?.let {
                Snackbar { Text(it) }
            }
        }
    }
}
