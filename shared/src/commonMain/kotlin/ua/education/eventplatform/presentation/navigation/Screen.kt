package ua.education.eventplatform.presentation.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
sealed interface Screen : NavKey {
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
    @Serializable
    data class EventDetails(val eventId: Long) : Screen

    @Serializable
    data class CategoryEvents(val categoryId: Long, val categoryName: String) : Screen

    @Serializable
    data object CreateEvent : Screen

    @Serializable
    data class EditEvent(val eventId: Long) : Screen

    // === Бронювання та замовлення (Ticketing Service) ===
    @Serializable
    data class BookTickets(
        val eventId: Long,
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    @Serializable
    data class OrderDetails(val orderId: Long) : Screen

    // === Квитки та валідація (Ticketing Service) ===
    @Serializable
    data class TicketDetails(
        val ticketPublicId: String,
        val eventTitle: String
    ) : Screen

    @Serializable
    data object TicketScanner : Screen

    @Serializable
    data class ManageTicketTypes(
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    // === Відгуки (Reviews Service) ===
    @Serializable
    data class EventReviews(
        val eventPublicId: String,
        val eventTitle: String
    ) : Screen

    @Serializable
    data class AddReview(
        val eventPublicId: String,
        val eventTitle: String,
        val ticketPublicId: String? = null
    ) : Screen

    // === Платежі та адміністрування (Payments.Api & Auth.Api UsersController) ===
    @Serializable
    data object Payments : Screen

    @Serializable
    data object UsersManagement : Screen
}

@Serializable
sealed class MainTab(val title: String) : NavKey {
    @Serializable
    data object Home : MainTab("Головна")

    @Serializable
    data object Search : MainTab("Пошук")

    @Serializable
    data object Tickets : MainTab("Квитки")

    @Serializable
    data object Management : MainTab("Керування")

    @Serializable
    data object Profile : MainTab("Профіль")
}
