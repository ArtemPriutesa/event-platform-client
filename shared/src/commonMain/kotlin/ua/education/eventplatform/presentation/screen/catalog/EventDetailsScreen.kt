package ua.education.eventplatform.presentation.screen.catalog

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneAttributeCard
import ua.education.eventplatform.presentation.components.NocturneBadgeTone
import ua.education.eventplatform.presentation.components.NocturneCircleIconButton
import ua.education.eventplatform.presentation.components.NocturneHeroBackdrop
import ua.education.eventplatform.presentation.components.NocturneStatusPill
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.components.NocturneTagChip
import ua.education.eventplatform.presentation.components.eventStatusLabel
import ua.education.eventplatform.presentation.components.eventStatusTone
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.formatIsoDateTime
import ua.education.eventplatform.presentation.utils.formatMoney
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@Composable
fun EventDetailsScreen(
    eventId: Long,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onEditEvent: (eventId: Long) -> Unit,
    onBookTickets: (eventId: Long, eventPublicId: String, eventTitle: String) -> Unit = { _, _, _ -> },
    onOpenReviews: (eventPublicId: String, eventTitle: String) -> Unit = { _, _ -> },
    onManageTicketTypes: (eventPublicId: String, eventTitle: String) -> Unit = { _, _ -> },
    onCategoryClick: (categoryId: Long, categoryName: String) -> Unit = { _, _ -> },
    onRequireAuth: (String) -> Unit = {},
    viewModel: EventDetailsViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val windowInfo = rememberAppWindowSizeInfo()
    val isExpanded = windowInfo.isExpanded
    val scheme = MaterialTheme.colorScheme

    LaunchedEffect(eventId, accessProfile.isAuthenticated) {
        viewModel.load(eventId, accessProfile)
    }

    val currentEvent = state.event
    val canManageThisEvent = currentEvent != null && accessProfile.canManageEvent(currentEvent.organizerId)
    var selectedTicketTypeId by remember(eventId, state.ticketTypes) {
        mutableStateOf(state.minTicketPrice?.id ?: state.ticketTypes.firstOrNull()?.id)
    }
    val selectedTicketType = state.ticketTypes.firstOrNull { it.id == selectedTicketTypeId }
        ?: state.minTicketPrice
        ?: state.ticketTypes.firstOrNull()

    Scaffold(
        containerColor = scheme.background,
        topBar = {
            EventDetailsTopBar(
                event = currentEvent,
                isExpanded = isExpanded,
                isSaved = currentEvent != null && currentEvent.id in state.savedEventIds,
                canManageThisEvent = canManageThisEvent,
                onBackClick = onBackClick,
                onToggleSaved = {
                    if (accessProfile.canUseLocalStorage) {
                        viewModel.toggleSaved()
                    } else {
                        onRequireAuth("Увійдіть в акаунт, щоб зберігати події в локальному сховищі")
                    }
                },
                onEditClick = { onEditEvent(eventId) }
            )
        },
        bottomBar = {
            // Sticky Bottom Booking Bar on Mobile/Compact
            val canShowBookingBar = !isExpanded && (accessProfile.canBookTickets || !accessProfile.isAuthenticated)
            if (canShowBookingBar && currentEvent != null) {
                val requiresSignIn = !accessProfile.isAuthenticated
                Surface(
                    color = scheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = when {
                                        selectedTicketType != null -> "Від"
                                        requiresSignIn -> "Замовлення"
                                        else -> "Квитки"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.onSurfaceVariant
                                )
                                Text(
                                    text = selectedTicketType?.let { formatMoney(it.price, it.currency) }
                                        ?: if (requiresSignIn) "Потрібен вхід" else "Деталі",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = scheme.onSurface
                                )
                            }
                            Button(
                                onClick = { onBookTickets(currentEvent.id, currentEvent.publicId, currentEvent.title) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Text(
                                    text = if (requiresSignIn) "Увійти та замовити" else "Забронювати квиток",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            currentEvent == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.error ?: "Подію не знайдено.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = { viewModel.load(eventId, accessProfile) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Спробувати ще раз")
                    }
                }
            }

            isExpanded -> DesktopEventDetailsBody(
                event = currentEvent,
                ticketTypes = state.ticketTypes,
                selectedTicketType = selectedTicketType,
                onSelectTicketType = { selectedTicketTypeId = it.id },
                reviewsCount = state.reviews.size,
                averageRating = state.averageRating,
                accessProfile = accessProfile,
                canManageThisEvent = canManageThisEvent,
                onBookTickets = { onBookTickets(currentEvent.id, currentEvent.publicId, currentEvent.title) },
                onCategoryClick = { onCategoryClick(currentEvent.categoryId, currentEvent.categoryName) },
                onOpenReviews = { onOpenReviews(currentEvent.publicId, currentEvent.title) },
                onManageTicketTypes = { onManageTicketTypes(currentEvent.publicId, currentEvent.title) },
                modifier = Modifier.padding(innerPadding)
            )

            else -> MobileEventDetailsBody(
                event = currentEvent,
                ticketTypes = state.ticketTypes,
                selectedTicketType = selectedTicketType,
                onSelectTicketType = { selectedTicketTypeId = it.id },
                reviewsCount = state.reviews.size,
                averageRating = state.averageRating,
                accessProfile = accessProfile,
                canManageThisEvent = canManageThisEvent,
                onCategoryClick = { onCategoryClick(currentEvent.categoryId, currentEvent.categoryName) },
                onOpenReviews = { onOpenReviews(currentEvent.publicId, currentEvent.title) },
                onManageTicketTypes = { onManageTicketTypes(currentEvent.publicId, currentEvent.title) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun EventDetailsTopBar(
    event: CatalogEvent?,
    isExpanded: Boolean,
    isSaved: Boolean,
    canManageThisEvent: Boolean,
    onBackClick: () -> Unit,
    onToggleSaved: () -> Unit,
    onEditClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = scheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        horizontal = if (isExpanded) 32.dp else 16.dp,
                        vertical = if (isExpanded) 14.dp else 10.dp
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    NocturneCircleIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBackClick
                    )
                    if (isExpanded && event != null) {
                        Column {
                            if (event.categoryName.isNotBlank()) {
                                Text(
                                    text = event.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scheme.primary
                                )
                            }
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = scheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(
                            text = "Деталі події",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isExpanded && event != null && event.status.isNotBlank()) {
                        NocturneStatusPill(
                            text = eventStatusLabel(event.status),
                            tone = eventStatusTone(event.status)
                        )
                    }
                    if (event != null) {
                        NocturneCircleIconButton(
                            icon = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Видалити збережений квиток" else "Зберегти квиток",
                            onClick = onToggleSaved
                        )
                    }
                    if (canManageThisEvent) {
                        if (isExpanded) {
                            OutlinedButton(
                                onClick = onEditClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, scheme.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = scheme.surfaceContainerHigh,
                                    contentColor = scheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Редагувати подію", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            NocturneCircleIconButton(
                                icon = Icons.Default.Edit,
                                contentDescription = "Редагувати подію",
                                onClick = onEditClick
                            )
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesktopEventDetailsBody(
    event: CatalogEvent,
    ticketTypes: List<EventTicketType>,
    selectedTicketType: EventTicketType?,
    onSelectTicketType: (EventTicketType) -> Unit,
    reviewsCount: Int,
    averageRating: Double?,
    accessProfile: UserAccessProfile,
    canManageThisEvent: Boolean,
    onBookTickets: () -> Unit,
    onCategoryClick: () -> Unit,
    onOpenReviews: () -> Unit,
    onManageTicketTypes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1152.dp)
                .padding(32.dp),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left Column (7/12): Hero, Meta Cards, Description, Tags, Actions
            Column(
                modifier = Modifier.weight(7f),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                NocturneHeroBackdrop(seed = event.id, height = 300.dp) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NocturneStatusPill(
                            text = if (event.status.equals("Published", ignoreCase = true)) {
                                "Продаж відкрито"
                            } else {
                                eventStatusLabel(event.status)
                            },
                            tone = eventStatusTone(event.status)
                        )
                        Text(
                            text = event.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = extended.heroOnScrim,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 3-Column Metadata Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    NocturneAttributeCard(
                        label = "Дата і час",
                        value = formatIsoDateTime(event.startsAt),
                        accentColor = scheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    NocturneAttributeCard(
                        label = "Локація",
                        value = event.venue?.name ?: "Уточнюється",
                        subtitle = event.venue?.city,
                        accentColor = scheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    val ratingValue = if (averageRating != null) {
                        val rounded = ((averageRating * 10).toInt() / 10.0)
                        "$rounded · $reviewsCount відгуків"
                    } else if (reviewsCount > 0) {
                        "$reviewsCount відгуків"
                    } else {
                        "Ще немає"
                    }
                    NocturneAttributeCard(
                        label = "Рейтинг",
                        value = ratingValue,
                        accentColor = scheme.tertiary,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = accessProfile.canReadReviews, onClick = onOpenReviews)
                    )
                }

                event.description?.takeIf { it.isNotBlank() }?.let { description ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Опис події",
                            style = MaterialTheme.typography.titleLarge,
                            color = scheme.onSurface
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }

                if (event.tags.isNotEmpty() || event.categoryName.isNotBlank()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (event.categoryName.isNotBlank()) {
                            NocturneTagChip(
                                label = event.categoryName,
                                onClick = onCategoryClick
                            )
                        }
                        event.tags.forEach { tag ->
                            NocturneTagChip(label = "#$tag")
                        }
                    }
                }

                // Secondary Actions: Reviews & Manage Ticket Types
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (accessProfile.canReadReviews) {
                        OutlinedButton(
                            onClick = onOpenReviews,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, scheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface
                            ),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (reviewsCount > 0) "Відгуки ($reviewsCount)" else "Переглянути відгуки",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    if (accessProfile.canManageTicketTypes && canManageThisEvent) {
                        OutlinedButton(
                            onClick = onManageTicketTypes,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, scheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = scheme.surfaceContainerHigh,
                                contentColor = scheme.onSurface
                            ),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Типи квитків", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Right Column (5/12): Ticket Tier Selection & Checkout Card
            NocturneSurfaceCard(
                modifier = Modifier.weight(5f),
                containerColor = scheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Оберіть тип квитка",
                        style = MaterialTheme.typography.titleLarge,
                        color = scheme.onSurface
                    )

                    if (ticketTypes.isEmpty()) {
                        Text(
                            text = if (!accessProfile.isAuthenticated) {
                                "Авторизуйтесь, щоб переглянути доступні типи квитків та оформити замовлення."
                            } else {
                                "Перевірте доступність типів квитків на сторінці бронювання."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ticketTypes.forEach { tier ->
                                TicketTierOptionCard(
                                    tier = tier,
                                    selected = selectedTicketType?.id == tier.id,
                                    onClick = { onSelectTicketType(tier) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Разом (1 квиток)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = selectedTicketType?.let { formatMoney(it.price, it.currency) } ?: "—",
                            style = MaterialTheme.typography.headlineMedium,
                            color = scheme.onSurface
                        )
                    }

                    if (accessProfile.canBookTickets || !accessProfile.isAuthenticated) {
                        val requiresSignIn = !accessProfile.isAuthenticated
                        Button(
                            onClick = onBookTickets,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = if (requiresSignIn) Icons.AutoMirrored.Filled.Login else Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (requiresSignIn) "Увійти та забронювати" else "Забронювати квиток",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MobileEventDetailsBody(
    event: CatalogEvent,
    ticketTypes: List<EventTicketType>,
    selectedTicketType: EventTicketType?,
    onSelectTicketType: (EventTicketType) -> Unit,
    reviewsCount: Int,
    averageRating: Double?,
    accessProfile: UserAccessProfile,
    canManageThisEvent: Boolean,
    onCategoryClick: () -> Unit,
    onOpenReviews: () -> Unit,
    onManageTicketTypes: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Banner
        NocturneHeroBackdrop(seed = event.id, height = 200.dp) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (event.categoryName.isNotBlank()) {
                    Text(
                        text = event.categoryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.heroAccent,
                        modifier = Modifier.clickable(onClick = onCategoryClick)
                    )
                }
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = extended.heroOnScrim,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 2-Column Meta Info Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NocturneAttributeCard(
                label = "Дата і час",
                value = formatIsoDateTime(event.startsAt),
                accentColor = scheme.primary,
                modifier = Modifier.weight(1f)
            )
            NocturneAttributeCard(
                label = "Локація",
                value = event.venue?.name ?: "Уточнюється",
                accentColor = scheme.secondary,
                modifier = Modifier.weight(1f)
            )
        }

        // Description
        event.description?.takeIf { it.isNotBlank() }?.let { description ->
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }

        // Ticket Tiers
        if (ticketTypes.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Типи квитків",
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                ticketTypes.forEach { tier ->
                    TicketTierOptionCard(
                        tier = tier,
                        selected = selectedTicketType?.id == tier.id,
                        onClick = { onSelectTicketType(tier) }
                    )
                }
            }
        }

        if (event.tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                event.tags.forEach { tag ->
                    NocturneTagChip(label = "#$tag")
                }
            }
        }

        // Reviews & Management Actions
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (accessProfile.canReadReviews) {
                val ratingSuffix = averageRating?.let { " · ${((it * 10).toInt() / 10.0)}★" } ?: ""
                OutlinedButton(
                    onClick = onOpenReviews,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface
                    )
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (reviewsCount > 0) "Відгуки ($reviewsCount)$ratingSuffix" else "Переглянути відгуки",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (accessProfile.canManageTicketTypes && canManageThisEvent) {
                OutlinedButton(
                    onClick = onManageTicketTypes,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, scheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = scheme.surfaceContainerHigh,
                        contentColor = scheme.onSurface
                    )
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Керувати типами квитків", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun TicketTierOptionCard(
    tier: EventTicketType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        selected = selected,
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tier.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface
                )
                Text(
                    text = "Залишилось ${tier.availableQuantity} з ${tier.totalQuantity} місць",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = formatMoney(tier.price, tier.currency),
                style = NocturneTheme.monoStyle,
                color = if (selected) scheme.primary else scheme.onSurface
            )
        }
    }
}
