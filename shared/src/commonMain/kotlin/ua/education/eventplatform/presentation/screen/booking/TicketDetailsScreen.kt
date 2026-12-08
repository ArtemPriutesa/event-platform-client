package ua.education.eventplatform.presentation.screen.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.QrCodeMatrix
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.localizedTicketStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TicketDetailsScreen(
    ticketPublicId: String,
    eventTitle: String,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onAddReview: (eventPublicId: String, eventTitle: String, ticketPublicId: String) -> Unit,
    viewModel: TicketDetailsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(ticketPublicId) {
        viewModel.load(ticketPublicId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Цифровий квиток", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        val savedTicket = state.savedTicket
        val remoteTicket = state.remoteTicket
        val resolvedTitle = remoteTicket?.eventTitle?.ifBlank { eventTitle }
            ?: savedTicket?.title?.ifBlank { eventTitle }
            ?: eventTitle
        val resolvedEventPublicId = remoteTicket?.eventPublicId ?: savedTicket?.eventPublicId
        val resolvedCode = remoteTicket?.ticketPublicId ?: savedTicket?.ticketCode ?: ticketPublicId
        val resolvedType = remoteTicket?.ticketTypeName
            ?: savedTicket?.let { "${it.ticketTypeName} • ${it.seatSection}" }
            ?: "Електронний квиток"
        val resolvedStatus = remoteTicket?.let { localizedTicketStatus(it.status) }
            ?: savedTicket?.status
            ?: "Дійсний"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Digital pass card with QR code matrix
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QrCodeMatrix(data = resolvedCode, size = 176.dp)

                    Text(
                        text = resolvedCode,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "$resolvedType • $resolvedStatus",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }

            Text(
                text = resolvedTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            savedTicket?.categoryName?.takeIf { it.isNotBlank() }?.let { category ->
                Text(
                    text = category,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TicketInfoRow(
                        icon = Icons.Default.ConfirmationNumber,
                        title = "Код квитка",
                        subtitle = resolvedCode
                    )

                    remoteTicket?.let { rt ->
                        HorizontalDivider()
                        TicketInfoRow(
                            icon = Icons.Default.Event,
                            title = "Випущено",
                            subtitle = formatIsoDateTime(rt.issuedAt) +
                                (rt.usedAt?.let { "\nВикористано: ${formatIsoDateTime(it)}" } ?: "")
                        )
                    }

                    savedTicket?.let { st ->
                        HorizontalDivider()
                        TicketInfoRow(
                            icon = Icons.Default.Event,
                            title = "Дата та час події",
                            subtitle = "${formatIsoDateTime(st.startsAt)} — ${formatIsoDateTime(st.endsAt)}"
                        )
                        st.venue?.let { venue ->
                            HorizontalDivider()
                            val fullLocation = listOf(venue.address, venue.city, venue.country)
                                .filter { it.isNotBlank() }
                                .joinToString(", ")
                            TicketInfoRow(
                                icon = Icons.Default.LocationOn,
                                title = venue.name,
                                subtitle = "$fullLocation (${venue.capacity} місць${venue.capacityTier.takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""})"
                            )
                        }
                        if (st.organizerName.isNotBlank()) {
                            HorizontalDivider()
                            TicketInfoRow(
                                icon = Icons.Default.Person,
                                title = "Організатор",
                                subtitle = st.organizerName
                            )
                        }
                    }
                }
            }

            if (savedTicket != null && savedTicket.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    savedTicket.tags.forEach { tag ->
                        SuggestionChip(onClick = {}, label = { Text("#$tag") })
                    }
                }
            }

            savedTicket?.description?.takeIf { it.isNotBlank() }?.let { description ->
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Write review action (wired to Reviews.Api!)
            if (accessProfile.canWriteReviews && !resolvedEventPublicId.isNullOrBlank()) {
                Button(
                    onClick = { onAddReview(resolvedEventPublicId, resolvedTitle, resolvedCode) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Написати відгук про подію", fontWeight = FontWeight.Bold)
                }
            }

            if (savedTicket != null) {
                OutlinedButton(
                    onClick = { viewModel.deleteLocal(savedTicket.eventId, onBackClick) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Видалити з локальних збережень", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TicketInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
