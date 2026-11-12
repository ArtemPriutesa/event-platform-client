package ua.education.eventplatform.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.usecase.IsOnboardingCompletedUseCase
import ua.education.eventplatform.presentation.screen.AuthScreen
import ua.education.eventplatform.presentation.screen.MainScreen
import ua.education.eventplatform.presentation.screen.SplashScreen
import ua.education.eventplatform.presentation.screen.booking.*
import ua.education.eventplatform.presentation.screen.catalog.*
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingEffect
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingPagerScreen
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingViewModel
import ua.education.eventplatform.presentation.screen.reviews.*

@Composable
fun NavigationHost() {
    val navController = rememberNavController()
    val isOnboardingCompleted: IsOnboardingCompletedUseCase = koinInject()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash
    ) {
        // === Старт та Авторизація ===
        composable<Screen.Splash> {
            SplashScreen(
                onSplashFinished = {
                    val destination = if (isOnboardingCompleted()) {
                        Screen.Auth
                    } else {
                        Screen.Onboarding
                    }
                    navController.navigate(destination) {
                        popUpTo<Screen.Splash> { inclusive = true }
                    }
                }
            )
        }

        composable<Screen.Onboarding> {
            val onboardingViewModel = koinViewModel<OnboardingViewModel>()
            val state by onboardingViewModel.state.collectAsState()

            LaunchedEffect(onboardingViewModel) {
                onboardingViewModel.effects.collect { effect ->
                    when (effect) {
                        OnboardingEffect.NavigateToAuth -> navController.navigate(Screen.Auth) {
                            popUpTo<Screen.Onboarding> { inclusive = true }
                        }
                    }
                }
            }

            OnboardingPagerScreen(
                state = state,
                onIntent = onboardingViewModel::onIntent,
            )
        }

        composable<Screen.Auth> {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Main) {
                        popUpTo<Screen.Auth> { inclusive = true }
                    }
                }
            )
        }

        // === Головний екран з вкладками (Bottom Navigation) ===
        composable<Screen.Main> {
            MainScreen(
                onNavigateToEventDetails = { eventId ->
                    navController.navigate(Screen.EventDetails(eventId))
                },
                onNavigateToCategory = { categoryId, categoryName ->
                    navController.navigate(Screen.CategoryEvents(categoryId, categoryName))
                },
                onNavigateToCreateEvent = {
                    navController.navigate(Screen.CreateEvent)
                },
                onNavigateToTicketDetails = { ticketPublicId, eventTitle ->
                    navController.navigate(Screen.TicketDetails(ticketPublicId, eventTitle))
                },
                onNavigateToOrderDetails = { orderId ->
                    navController.navigate(Screen.OrderDetails(orderId))
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.TicketScanner)
                },
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // === Каталог подій (EventCatalog.Api) ===
        // GET /api/events/{id}
        composable<Screen.EventDetails> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.EventDetails>()
            EventDetailsScreen(
                eventId = route.eventId,
                onBackClick = { navController.popBackStack() },
                onBookTickets = { eventId, eventPublicId, eventTitle ->
                    navController.navigate(Screen.BookTickets(eventId, eventPublicId, eventTitle))
                },
                onViewReviews = { eventPublicId, eventTitle ->
                    navController.navigate(Screen.EventReviews(eventPublicId, eventTitle))
                },
                onAddReview = { eventPublicId, eventTitle ->
                    navController.navigate(Screen.AddReview(eventPublicId, eventTitle))
                },
                onManageTickets = { eventPublicId, eventTitle ->
                    navController.navigate(Screen.ManageTicketTypes(eventPublicId, eventTitle))
                },
                onEditEvent = { eventId ->
                    navController.navigate(Screen.EditEvent(eventId))
                }
            )
        }

        // GET /api/events?categoryId={categoryId}
        composable<Screen.CategoryEvents> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.CategoryEvents>()
            CategoryEventsScreen(
                categoryId = route.categoryId,
                categoryName = route.categoryName,
                onBackClick = { navController.popBackStack() },
                onEventClick = { eventId ->
                    navController.navigate(Screen.EventDetails(eventId))
                }
            )
        }

        // POST /api/events
        composable<Screen.CreateEvent> {
            CreateEditEventScreen(
                eventId = null,
                onBackClick = { navController.popBackStack() },
                onSavedSuccess = { navController.popBackStack() }
            )
        }

        // PUT /api/events/{id}
        composable<Screen.EditEvent> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.EditEvent>()
            CreateEditEventScreen(
                eventId = route.eventId,
                onBackClick = { navController.popBackStack() },
                onSavedSuccess = { navController.popBackStack() }
            )
        }

        // === Бронювання та замовлення (Ticketing.Api) ===
        // GET /api/ticket-types?eventPublicId={guid}, POST /api/reservations
        composable<Screen.BookTickets> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.BookTickets>()
            BookTicketsScreen(
                eventId = route.eventId,
                eventPublicId = route.eventPublicId,
                eventTitle = route.eventTitle,
                onBackClick = { navController.popBackStack() },
                onNavigateToCheckout = { reservationId ->
                    navController.navigate(Screen.Checkout(reservationId))
                }
            )
        }

        // GET /api/reservations/{id}, POST /api/reservations/{id}/confirm, POST /cancel
        composable<Screen.Checkout> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.Checkout>()
            CheckoutScreen(
                reservationId = route.reservationId,
                onBackClick = { navController.popBackStack() },
                onPaymentSuccess = { orderId ->
                    navController.navigate(Screen.OrderDetails(orderId)) {
                        popUpTo<Screen.Main> { inclusive = false }
                    }
                },
                onCancelReservation = { navController.popBackStack() }
            )
        }

        // GET /api/aggregator/orders/{id}/full або GET /api/reservations/{id}
        composable<Screen.OrderDetails> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.OrderDetails>()
            OrderDetailsScreen(
                orderId = route.orderId,
                onBackClick = { navController.popBackStack() },
                onTicketClick = { ticketPublicId, eventTitle ->
                    navController.navigate(Screen.TicketDetails(ticketPublicId, eventTitle))
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Main) {
                        popUpTo<Screen.Main> { inclusive = true }
                    }
                }
            )
        }

        // === Квитки та валідація (Ticketing.Api) ===
        // Електронний квиток з QR-кодом
        composable<Screen.TicketDetails> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.TicketDetails>()
            TicketDetailsScreen(
                ticketPublicId = route.ticketPublicId,
                eventTitle = route.eventTitle,
                onBackClick = { navController.popBackStack() },
                onAddReview = { eventPublicId, eventTitle, ticketPublicId ->
                    navController.navigate(Screen.AddReview(eventPublicId, eventTitle, ticketPublicId))
                }
            )
        }

        // POST /api/tickets/{publicId}/use
        composable<Screen.TicketScanner> {
            TicketScannerScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // POST /api/ticket-types, PUT /api/ticket-types/{id}/price
        composable<Screen.ManageTicketTypes> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.ManageTicketTypes>()
            ManageTicketTypesScreen(
                eventPublicId = route.eventPublicId,
                eventTitle = route.eventTitle,
                onBackClick = { navController.popBackStack() }
            )
        }

        // === Відгуки (Reviews.Api) ===
        // GET /api/reviews?eventPublicId={guid}
        composable<Screen.EventReviews> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.EventReviews>()
            EventReviewsScreen(
                eventPublicId = route.eventPublicId,
                eventTitle = route.eventTitle,
                onBackClick = { navController.popBackStack() },
                onAddReviewClick = { eventPublicId, eventTitle ->
                    navController.navigate(Screen.AddReview(eventPublicId, eventTitle))
                }
            )
        }

        // POST /api/reviews
        composable<Screen.AddReview> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.AddReview>()
            AddReviewScreen(
                eventPublicId = route.eventPublicId,
                eventTitle = route.eventTitle,
                ticketPublicId = route.ticketPublicId,
                onBackClick = { navController.popBackStack() },
                onReviewSubmitted = { navController.popBackStack() }
            )
        }
    }
}
