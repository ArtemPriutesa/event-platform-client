package ua.education.eventplatform.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {
    // === Базова авторизація та старт ===
    @Serializable
    data object Splash : Screen

    @Serializable
    data object Onboarding : Screen

    @Serializable
    data object Auth : Screen

    // Головний екран з вкладками (Bottom Navigation)
    @Serializable
    data object Main : Screen

    // === Каталог подій (EventCatalog Service) ===
    // GET /api/events/{id}
    @Serializable
    data class EventDetails(val eventId: Long) : Screen

    // GET /api/events?categoryId={categoryId}
    @Serializable
    data class CategoryEvents(val categoryId: Long, val categoryName: String) : Screen

    // POST /api/events
    @Serializable
    data object CreateEvent : Screen

    // PUT /api/events/{id}, POST /api/events/{id}/publish, finish, cancel, DELETE
    @Serializable
    data class EditEvent(val eventId: Long) : Screen

    // === Бронювання та замовлення (Ticketing Service) ===
    // GET /api/ticket-types?eventPublicId={guid}, POST /api/reservations
    @Serializable
    data class BookTickets(
        val eventId: Long,
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    // GET /api/reservations/{id}, POST /api/reservations/{id}/confirm, POST /cancel
    @Serializable
    data class Checkout(val reservationId: Long) : Screen

    // GET /api/aggregator/orders/{id}/full або GET /api/reservations/{id}
    @Serializable
    data class OrderDetails(val orderId: Long) : Screen

    // === Квитки та валідація (Ticketing Service) ===
    // Електронний квиток з QR-кодом
    @Serializable
    data class TicketDetails(
        val ticketPublicId: String,
        val eventTitle: String
    ) : Screen

    // POST /api/tickets/{publicId}/use (сканер/валідатор квитків на вході)
    @Serializable
    data object TicketScanner : Screen

    // POST /api/ticket-types, PUT /api/ticket-types/{id}/price
    @Serializable
    data class ManageTicketTypes(
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    // === Відгуки (Reviews Service) ===
    // GET /api/reviews?eventPublicId={guid}
    @Serializable
    data class EventReviews(
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    // POST /api/reviews
    @Serializable
    data class AddReview(
        val eventPublicId: String,
        val eventTitle: String,
        val ticketPublicId: String? = null
    ) : Screen
}

@Serializable
sealed class MainTab(val title: String) {
    @Serializable
    data object Home : MainTab("Головна")

    @Serializable
    data object Search : MainTab("Пошук")

    @Serializable
    data object Tickets : MainTab("Квитки")

    @Serializable
    data object Profile : MainTab("Профіль")
}
