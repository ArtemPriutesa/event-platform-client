package ua.education.eventplatform.presentation.screen.reviews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventReviewsScreen(
    eventPublicId: String,
    eventTitle: String,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onAddReviewClick: (eventPublicId: String, eventTitle: String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Відгуки", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            if (accessProfile.canWriteReviews) {
                ExtendedFloatingActionButton(
                    onClick = { onAddReviewClick(eventPublicId, eventTitle) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Написати відгук") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(eventTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Відгуків поки немає.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
