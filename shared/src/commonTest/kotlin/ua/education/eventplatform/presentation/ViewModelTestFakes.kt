package ua.education.eventplatform.presentation

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.CreateReservationPayload
import ua.education.eventplatform.domain.model.CreateReviewPayload
import ua.education.eventplatform.domain.model.CreateTicketTypePayload
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.EventTicketType
import ua.education.eventplatform.domain.model.EventVenue
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.model.ReservationDetails
import ua.education.eventplatform.domain.model.ReservationSummary
import ua.education.eventplatform.domain.model.SavedTicket
import ua.education.eventplatform.domain.model.TicketTypesPage
import ua.education.eventplatform.domain.model.TicketValidationOutcome
import ua.education.eventplatform.domain.model.UpdateReviewPayload
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.repository.EventCatalogRepository
import ua.education.eventplatform.domain.repository.EventReviewsRepository
import ua.education.eventplatform.domain.repository.OnboardingRepository
import ua.education.eventplatform.domain.repository.SavedTicketRepository
import ua.education.eventplatform.domain.repository.TicketingRepository

internal class FakeOnboardingRepository : OnboardingRepository {
    var completed: Boolean = false
    var setCompletedCalls: Int = 0

    override fun isCompleted(): Boolean = completed

    override fun setCompleted() {
        completed = true
        setCompletedCalls++
    }
}

internal class FakeAuthRepository(
    initialProfile: UserAccessProfile = UserAccessProfile.Anonymous
) : AuthRepository {
    var loginHandler: suspend (String, String) -> Result<AuthSession> = { _, _ ->
        Result.Success(AuthSession(AuthTokens(accessToken = "access-token", refreshToken = "refresh-token")))
    }
    var registerHandler: suspend (String, String, String) -> Result<String> = { _, _, _ ->
        Result.Success("Реєстрація успішна")
    }
    var logoutHandler: suspend () -> Result<Unit> = { Result.Success(Unit) }

    var loginCalls: MutableList<Pair<String, String>> = mutableListOf()
    var registerCalls: MutableList<Triple<String, String, String>> = mutableListOf()
    var logoutCalls: Int = 0

    val accessProfileFlow = MutableStateFlow(initialProfile)

    fun setAccessProfile(profile: UserAccessProfile) {
        accessProfileFlow.value = profile
    }

    override suspend fun login(email: String, password: String): Result<AuthSession> {
        loginCalls += email to password
        return loginHandler(email, password)
    }

    override suspend fun register(name: String, email: String, password: String): Result<String> {
        registerCalls += Triple(name, email, password)
        return registerHandler(name, email, password)
    }

    override suspend fun logout(): Result<Unit> {
        logoutCalls++
        return logoutHandler()
    }

    override fun isUserAuthenticated(): Boolean = accessProfileFlow.value.isAuthenticated
    override fun getSavedTokens(): AuthTokens? = null
    override fun observeAccessProfile(): StateFlow<UserAccessProfile> = accessProfileFlow
    override fun currentAccessProfile(): UserAccessProfile = accessProfileFlow.value
}

internal class FakeEventCatalogRepository : EventCatalogRepository {
    data class PageRequest(
        val page: Int,
        val pageSize: Int,
        val categoryId: Long?,
        val search: String?,
        val status: String?
    )

    val pageRequests = mutableListOf<PageRequest>()
    var categoriesResult: Result<List<CatalogCategory>> = Result.Success(emptyList())
    var eventByIdHandler: suspend (Long) -> Result<CatalogEvent> = { Result.Failure("Not found") }
    var eventsPageHandler: suspend (PageRequest) -> Result<EventsPage> = { req ->
        Result.Success(EventsPage(emptyList(), req.page, req.pageSize, 0, false))
    }

    override suspend fun getEventsPage(
        page: Int,
        pageSize: Int,
        categoryId: Long?,
        search: String?,
        status: String?
    ): Result<EventsPage> {
        val request = PageRequest(page, pageSize, categoryId, search, status)
        pageRequests += request
        return eventsPageHandler(request)
    }

    override suspend fun getEventById(id: Long): Result<CatalogEvent> = eventByIdHandler(id)

    override suspend fun getCategories(): Result<List<CatalogCategory>> = categoriesResult
}

internal class FakeSavedTicketRepository(
    initialTickets: List<SavedTicket> = emptyList()
) : SavedTicketRepository {
    val ticketsFlow = MutableStateFlow(initialTickets)
    val deletedEventIds = mutableListOf<Long>()
    val toggledEvents = mutableListOf<CatalogEvent>()

    override fun observeSavedTickets(): Flow<List<SavedTicket>> = ticketsFlow

    override fun observeSavedEventIds(): Flow<Set<Long>> =
        ticketsFlow.map { list -> list.map { it.eventId }.toSet() }

    override suspend fun getSavedTicketByCode(ticketCode: String): SavedTicket? =
        ticketsFlow.value.firstOrNull { it.ticketCode == ticketCode }

    override suspend fun saveEventAsTicket(event: CatalogEvent) {
        val existing = ticketsFlow.value.filterNot { it.eventId == event.id }
        ticketsFlow.value = existing + SavedTicket(
            eventId = event.id,
            eventPublicId = event.publicId,
            organizerId = event.organizerId,
            organizerName = event.organizerName,
            categoryId = event.categoryId,
            categoryName = event.categoryName,
            title = event.title,
            description = event.description,
            startsAt = event.startsAt,
            endsAt = event.endsAt,
            status = event.status,
            ticketCode = "TKT-${event.id}",
            savedAtEpochMillis = 1_700_000_000_000L
        )
    }

    override suspend fun deleteSavedTicket(eventId: Long) {
        deletedEventIds += eventId
        ticketsFlow.value = ticketsFlow.value.filterNot { it.eventId == eventId }
    }

    override suspend fun toggleSavedTicket(event: CatalogEvent): Boolean {
        toggledEvents += event
        val exists = ticketsFlow.value.any { it.eventId == event.id }
        return if (exists) {
            deleteSavedTicket(event.id)
            false
        } else {
            saveEventAsTicket(event)
            true
        }
    }
}

internal class FakeTicketingRepository : TicketingRepository {
    var ticketTypesHandler: suspend (String?) -> Result<TicketTypesPage> = {
        Result.Success(TicketTypesPage(emptyList(), 0, 1, 50, false))
    }
    var reservationsResult: Result<List<ReservationSummary>> = Result.Success(emptyList())
    var reservationByIdHandler: suspend (Long) -> Result<ReservationDetails> = {
        Result.Failure("Not found")
    }
    var createReservationHandler: suspend (CreateReservationPayload) -> Result<ReservationDetails> = {
        Result.Failure("Not implemented")
    }
    var deleteReservationHandler: suspend (Long) -> Result<Unit> = { Result.Success(Unit) }

    var getTicketTypesCalls: Int = 0
    val createdPayloads = mutableListOf<CreateReservationPayload>()
    val deletedReservationIds = mutableListOf<Long>()

    override suspend fun getTicketTypes(
        eventPublicId: String?,
        page: Int,
        pageSize: Int,
        search: String?,
        minPrice: Double?,
        maxPrice: Double?,
        sortBy: String,
        sortDir: String
    ): Result<TicketTypesPage> {
        getTicketTypesCalls++
        return ticketTypesHandler(eventPublicId)
    }

    override suspend fun getTicketTypeById(id: Long): Result<EventTicketType> = Result.Failure("Unused")
    override suspend fun createTicketType(payload: CreateTicketTypePayload): Result<EventTicketType> = Result.Failure("Unused")
    override suspend fun changeTicketTypePrice(id: Long, price: Double): Result<Unit> = Result.Failure("Unused")
    override suspend fun getReservations(): Result<List<ReservationSummary>> = reservationsResult
    override suspend fun getReservationById(id: Long): Result<ReservationDetails> = reservationByIdHandler(id)

    override suspend fun createReservation(payload: CreateReservationPayload): Result<ReservationDetails> {
        createdPayloads += payload
        return createReservationHandler(payload)
    }

    override suspend fun updateReservationNote(id: Long, note: String?): Result<Unit> = Result.Success(Unit)
    override suspend fun confirmReservation(id: Long): Result<Unit> = Result.Success(Unit)
    override suspend fun cancelReservation(id: Long): Result<Unit> = Result.Success(Unit)

    override suspend fun deleteReservation(id: Long): Result<Unit> {
        deletedReservationIds += id
        return deleteReservationHandler(id)
    }

    override suspend fun useTicket(ticketPublicId: String): TicketValidationOutcome =
        TicketValidationOutcome.Validated(ticketPublicId)
}

internal class FakeEventReviewsRepository : EventReviewsRepository {
    var getReviewsCalls: Int = 0
    var reviewsHandler: suspend (String?) -> Result<List<EventReview>> = { Result.Success(emptyList()) }

    override suspend fun getReviews(
        eventPublicId: String?,
        search: String?,
        page: Int,
        pageSize: Int
    ): Result<List<EventReview>> {
        getReviewsCalls++
        return reviewsHandler(eventPublicId)
    }

    override suspend fun getReviewById(id: String): Result<EventReview> = Result.Failure("Unused")
    override suspend fun createReview(payload: CreateReviewPayload): Result<EventReview> = Result.Failure("Unused")
    override suspend fun updateReview(id: String, payload: UpdateReviewPayload): Result<Unit> = Result.Failure("Unused")
    override suspend fun deleteReview(id: String, expectedVersion: Long): Result<Unit> = Result.Failure("Unused")
}

internal fun sampleCatalogEvent(
    id: Long = 1L,
    title: String = "Kyiv Tech Summit",
    status: String = "Published"
): CatalogEvent = CatalogEvent(
    id = id,
    publicId = "event-pub-$id",
    organizerId = 7L,
    organizerName = "Kyiv Live",
    categoryId = 2L,
    categoryName = "Tech",
    title = title,
    description = "Annual conference",
    startsAt = "2026-12-20T10:00:00Z",
    endsAt = "2026-12-20T18:00:00Z",
    status = status,
    venue = EventVenue("Expo Center", "Brovarskyi Ave, 15", "Kyiv", "Ukraine", 1200),
    tags = listOf("Kotlin", "Mobile")
)

internal fun sampleTicketType(
    id: Long = 10L,
    name: String = "Standard",
    price: Double = 500.0,
    currency: String = "UAH",
    availableQuantity: Int = 50
): EventTicketType = EventTicketType(
    id = id,
    eventPublicId = "event-pub-1",
    eventTitleSnapshot = "Kyiv Tech Summit",
    name = name,
    description = null,
    price = price,
    currency = currency,
    totalQuantity = 100,
    reservedQuantity = 10,
    soldQuantity = 100 - 10 - availableQuantity,
    availableQuantity = availableQuantity
)
