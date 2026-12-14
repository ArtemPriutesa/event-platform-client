package ua.education.eventplatform.presentation.screen.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneCircleIconButton
import ua.education.eventplatform.presentation.components.NocturneStatusPill
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.components.NocturneTagChip
import ua.education.eventplatform.presentation.components.categoryAccentColor
import ua.education.eventplatform.presentation.components.reservationStatusLabel
import ua.education.eventplatform.presentation.components.reservationStatusTone
import ua.education.eventplatform.presentation.components.ticketStatusLabel
import ua.education.eventplatform.presentation.components.ticketStatusTone
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@Composable
fun TicketsScreen(
    accessProfile: UserAccessProfile,
    onTicketClick: (ticketPublicId: String, eventTitle: String) -> Unit,
    onOrderClick: (Long) -> Unit,
    onScanClick: () -> Unit,
    initialTab: Int = 0,
    viewModel: TicketsViewModel = koinViewModel()
) {
    val savedTickets by viewModel.savedTickets.collectAsState()
    val remoteState by viewModel.remoteState.collectAsState()
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab.coerceIn(0, 1)) }
    val windowInfo = rememberAppWindowSizeInfo()
    val isExpanded = windowInfo.isExpanded
    val scheme = MaterialTheme.colorScheme
    val columns = if (isExpanded || windowInfo.isMedium) 2 else 1

    val totalTicketsCount = remoteState.issuedTickets.size + savedTickets.size
    val ticketsTabTitle = if (isExpanded) "Мої квитки ($totalTicketsCount)" else "Квитки ($totalTicketsCount)"
    val ordersTabTitle = if (accessProfile.canViewAllOrders) {
        "Усі замовлення (${remoteState.reservations.size})"
    } else {
        "Замовлення (${remoteState.reservations.size})"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1152.dp),
            contentPadding = PaddingValues(
                horizontal = if (isExpanded) 32.dp else 16.dp,
                vertical = if (isExpanded) 32.dp else 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(if (isExpanded) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isExpanded) 20.dp else 16.dp)
        ) {
            // Header
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = if (isExpanded) Alignment.Top else Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isExpanded) "Квитки та замовлення" else "Мої квитки",
                            style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                            color = scheme.onSurface
                        )
                        Text(
                            text = if (isExpanded) {
                                "Активні перепустки з QR-кодами та історія ваших покупок"
                            } else {
                                "Перепустки та замовлення"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NocturneCircleIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = "Оновити",
                            onClick = viewModel::refreshRemote,
                            enabled = !remoteState.isLoading
                        )
                        if (accessProfile.canScanTickets) {
                            if (isExpanded) {
                                OutlinedButton(
                                    onClick = onScanClick,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, scheme.outlineVariant),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = scheme.surfaceContainerHigh,
                                        contentColor = scheme.onSurface
                                    ),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Сканер квитків",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            } else {
                                NocturneCircleIconButton(
                                    icon = Icons.Default.QrCodeScanner,
                                    contentDescription = "Сканер квитків",
                                    onClick = onScanClick
                                )
                            }
                        }
                    }
                }
            }

            // Pill Tab Switcher (Desktop inline pills + divider; Mobile segmented pill bar)
            item(key = "tabs", span = { GridItemSpan(maxLineSpan) }) {
                if (isExpanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NocturneTabPill(
                                text = ticketsTabTitle,
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 }
                            )
                            NocturneTabPill(
                                text = ordersTabTitle,
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 }
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CircleShape,
                        color = scheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, scheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            NocturneTabPill(
                                text = ticketsTabTitle,
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.weight(1f)
                            )
                            NocturneTabPill(
                                text = ordersTabTitle,
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Error Banner
            remoteState.error?.let { err ->
                item(key = "error_banner", span = { GridItemSpan(maxLineSpan) }) {
                    NocturneSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = scheme.errorContainer
                    ) {
                        Text(
                            text = err,
                            color = scheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                if (remoteState.isLoading && remoteState.issuedTickets.isEmpty() && savedTickets.isEmpty()) {
                    item(key = "loading_tickets", span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                if (remoteState.issuedTickets.isNotEmpty()) {
                    item(key = "header_issued", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Підтверджені квитки (${remoteState.issuedTickets.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.primary
                        )
                    }
                    items(
                        items = remoteState.issuedTickets,
                        key = { "issued_${it.ticketPublicId}" }
                    ) { issued ->
                        IssuedTicketPassCard(
                            ticket = issued,
                            isExpanded = isExpanded,
                            onOpenTicket = { onTicketClick(issued.ticketPublicId, issued.eventTitle) },
                            onOpenOrder = { onOrderClick(issued.reservationId) }
                        )
                    }
                }

                if (savedTickets.isNotEmpty()) {
                    item(key = "header_saved", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Збережені офлайн (${savedTickets.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                    items(
                        items = savedTickets,
                        key = { "saved_${it.eventId}" }
                    ) { ticket ->
                        SavedTicketPassCard(
                            ticket = ticket,
                            isExpanded = isExpanded,
                            onOpenTicket = { onTicketClick(ticket.ticketCode, ticket.title) },
                            onDeleteTicket = { viewModel.deleteTicket(ticket.eventId) }
                        )
                    }
                }

                if (!remoteState.isLoading && remoteState.issuedTickets.isEmpty() && savedTickets.isEmpty()) {
                    item(key = "empty_tickets", span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "Поки що немає квитків",
                            subtitle = "Забронюйте квитки на сторінці події або збережіть подію офлайн за допомогою іконки закладки."
                        )
                    }
                }
            } else {
                if (remoteState.isLoading && remoteState.reservations.isEmpty()) {
                    item(key = "loading_orders", span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                } else if (remoteState.reservations.isEmpty()) {
                    item(key = "empty_orders", span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "Замовлень ще немає",
                            subtitle = "Після бронювання квитків на подію ваше замовлення з'явиться тут для підтвердження та перегляду квитків."
                        )
                    }
                } else {
                    items(
                        items = remoteState.reservations,
                        key = { "res_${it.id}" }
                    ) { reservation ->
                        ReservationPassCard(
                            reservation = reservation,
                            isBusy = remoteState.busyReservationId == reservation.id,
                            canDelete = accessProfile.canBookTickets &&
                                !reservation.status.equals("Confirmed", ignoreCase = true),
                            onClick = { onOrderClick(reservation.id) },
                            onDelete = { viewModel.cancelOrDeleteReservation(reservation.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NocturneTabPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) scheme.primary else Color.Transparent
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
        )
    }
}

@Composable
private fun IssuedTicketPassCard(
    ticket: IssuedTicketOverview,
    isExpanded: Boolean,
    onOpenTicket: () -> Unit,
    onOpenOrder: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accent = categoryAccentColor(ticket.ticketTypeName, ticket.reservationId)
    val shortCode = ticket.ticketPublicId.take(12).uppercase()

    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenTicket
    ) {
        Column(
            modifier = Modifier.padding(if (isExpanded) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${ticket.ticketTypeName} · 1 квиток",
                        style = if (isExpanded) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = ticket.eventTitle,
                        style = if (isExpanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                NocturneStatusPill(
                    text = ticketStatusLabel(ticket.status),
                    tone = ticketStatusTone(ticket.status)
                )
            }

            // Nested Pass Details Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant)
            ) {
                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Дата випуску",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = formatIsoDateTime(ticket.issuedAt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurface
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Код перепустки",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = shortCode,
                                style = NocturneTheme.monoStyle,
                                color = scheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatIsoDateTime(ticket.issuedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = shortCode,
                            style = NocturneTheme.monoStyle,
                            color = scheme.secondary
                        )
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
            }

            // Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenOrder)
                        .padding(vertical = 4.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Замовлення #${ticket.reservationId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onOpenTicket,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isExpanded) "Відкрити QR" else "QR-код",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SavedTicketPassCard(
    ticket: SavedTicket,
    isExpanded: Boolean,
    onOpenTicket: () -> Unit,
    onDeleteTicket: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val accent = categoryAccentColor(ticket.categoryName, ticket.eventId)
    val venueLine = ticket.venue?.let { v ->
        listOf(v.name, v.city).filter { it.isNotBlank() }.joinToString(", ")
    }?.ifBlank { null } ?: ticket.organizerName.ifBlank { "Збережено офлайн" }

    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onOpenTicket
    ) {
        Column(
            modifier = Modifier.padding(if (isExpanded) 24.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val subtitleLabel = listOf(ticket.ticketTypeName, ticket.seatSection)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank { ticket.categoryName }
                    if (subtitleLabel.isNotBlank()) {
                        Text(
                            text = subtitleLabel,
                            style = if (isExpanded) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                            color = accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = ticket.title,
                        style = if (isExpanded) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                NocturneStatusPill(
                    text = ticketStatusLabel(ticket.status),
                    tone = ticketStatusTone(ticket.status)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant)
            ) {
                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Дата",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = formatIsoDateTime(ticket.startsAt),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurface
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Код перепустки",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                            Text(
                                text = ticket.ticketCode,
                                style = NocturneTheme.monoStyle,
                                color = scheme.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatIsoDateTime(ticket.startsAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = ticket.ticketCode,
                            style = NocturneTheme.monoStyle,
                            color = scheme.secondary
                        )
                    }
                }
            }

            if (ticket.tags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ticket.tags.forEach { tag ->
                        NocturneTagChip(label = "#$tag")
                    }
                }
            }

            if (isExpanded) {
                HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onDeleteTicket,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Видалити",
                            tint = scheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = venueLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = onOpenTicket,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isExpanded) "Відкрити QR" else "QR-код",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ReservationPassCard(
    reservation: ReservationSummary,
    isBusy: Boolean,
    canDelete: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Замовлення #${reservation.id}",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    NocturneStatusPill(
                        text = reservationStatusLabel(reservation.status),
                        tone = reservationStatusTone(reservation.status)
                    )
                    if (canDelete) {
                        IconButton(
                            onClick = onDelete,
                            enabled = !isBusy,
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Скасувати/видалити",
                                    tint = scheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = scheme.surfaceContainerLow,
                border = BorderStroke(1.dp, scheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = reservation.publicId.take(18).uppercase(),
                        style = NocturneTheme.monoStyle,
                        color = scheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Дійсне до: ${formatIsoDateTime(reservation.expiresAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String
) {
    val scheme = MaterialTheme.colorScheme
    NocturneSurfaceCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ConfirmationNumber,
                contentDescription = null,
                modifier = Modifier.size(36.dp),
                tint = scheme.onSurfaceVariant
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
