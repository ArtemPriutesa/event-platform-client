package ua.education.eventplatform.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ua.education.eventplatform.domain.usecase.IsOnboardingCompletedUseCase
import ua.education.eventplatform.domain.usecase.auth.IsUserAuthenticatedUseCase
import ua.education.eventplatform.presentation.screen.MainScreen
import ua.education.eventplatform.presentation.screen.SplashScreen
import ua.education.eventplatform.presentation.screen.auth.AuthEffect
import ua.education.eventplatform.presentation.screen.auth.AuthIntent
import ua.education.eventplatform.presentation.screen.auth.AuthScreen
import ua.education.eventplatform.presentation.screen.auth.AuthViewModel
import ua.education.eventplatform.presentation.screen.booking.BookTicketsScreen
import ua.education.eventplatform.presentation.screen.booking.CheckoutScreen
import ua.education.eventplatform.presentation.screen.booking.ManageTicketTypesScreen
import ua.education.eventplatform.presentation.screen.booking.OrderDetailsScreen
import ua.education.eventplatform.presentation.screen.booking.TicketDetailsScreen
import ua.education.eventplatform.presentation.screen.booking.TicketScannerScreen
import ua.education.eventplatform.presentation.screen.catalog.CategoryEventsScreen
import ua.education.eventplatform.presentation.screen.catalog.CreateEditEventScreen
import ua.education.eventplatform.presentation.screen.catalog.EventDetailsScreen
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingEffect
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingPagerScreen
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingViewModel
import ua.education.eventplatform.presentation.screen.reviews.AddReviewScreen
import ua.education.eventplatform.presentation.screen.reviews.EventReviewsScreen

private val navigationStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Screen.Splash.serializer())
            subclass(Screen.Onboarding.serializer())
            subclass(Screen.Auth.serializer())
            subclass(Screen.Main.serializer())
            subclass(Screen.EventDetails.serializer())
            subclass(Screen.CategoryEvents.serializer())
            subclass(Screen.CreateEvent.serializer())
            subclass(Screen.EditEvent.serializer())
            subclass(Screen.BookTickets.serializer())
            subclass(Screen.Checkout.serializer())
            subclass(Screen.OrderDetails.serializer())
            subclass(Screen.TicketDetails.serializer())
            subclass(Screen.TicketScanner.serializer())
            subclass(Screen.ManageTicketTypes.serializer())
            subclass(Screen.EventReviews.serializer())
            subclass(Screen.AddReview.serializer())
            subclass(MainTab.Home.serializer())
            subclass(MainTab.Search.serializer())
            subclass(MainTab.Tickets.serializer())
            subclass(MainTab.Profile.serializer())
        }
    }
}

@Composable
fun NavigationHost() {
    val backStack = rememberNavBackStack(navigationStateConfiguration, Screen.Splash)
    val isOnboardingCompleted: IsOnboardingCompletedUseCase = koinInject()
    val isUserAuthenticated: IsUserAuthenticatedUseCase = koinInject()

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Screen.Splash> {
                SplashScreen(
                    onSplashFinished = {
                        backStack.replaceRoot(
                            when {
                                !isOnboardingCompleted() -> Screen.Onboarding
                                isUserAuthenticated() -> MainTab.Home
                                else -> Screen.Auth
                            }
                        )
                    }
                )
            }
            entry<Screen.Onboarding> {
                val onboardingViewModel = koinViewModel<OnboardingViewModel>()
                val state by onboardingViewModel.state.collectAsState()

                LaunchedEffect(onboardingViewModel) {
                    onboardingViewModel.effects.collect { effect ->
                        when (effect) {
                            OnboardingEffect.NavigateToAuth -> backStack.replaceRoot(Screen.Auth)
                        }
                    }
                }

                OnboardingPagerScreen(state = state, onIntent = onboardingViewModel::onIntent)
            }
            entry<Screen.Auth> {
                val authViewModel = koinViewModel<AuthViewModel>()
                val state by authViewModel.state.collectAsState()

                LaunchedEffect(authViewModel) {
                    authViewModel.effects.collect { effect ->
                        when (effect) {
                            AuthEffect.NavigateToMain -> backStack.replaceRoot(MainTab.Home)
                            AuthEffect.NavigateToAuth -> backStack.replaceRoot(Screen.Auth)
                            is AuthEffect.ShowError -> Unit // Shown inline via state.authError
                        }
                    }
                }

                AuthScreen(state = state, onIntent = authViewModel::onIntent)
            }
            val renderMainTab: @Composable (MainTab) -> Unit = { tab ->
                val authViewModel = koinViewModel<AuthViewModel>()
                LaunchedEffect(authViewModel) {
                    authViewModel.effects.collect { effect ->
                        when (effect) {
                            AuthEffect.NavigateToAuth -> backStack.replaceRoot(Screen.Auth)
                            AuthEffect.NavigateToMain -> backStack.replaceRoot(MainTab.Home)
                            is AuthEffect.ShowError -> Unit
                        }
                    }
                }
                MainScreen(
                    currentTab = tab,
                    onTabSelected = { newTab ->
                        backStack.replaceRoot(newTab)
                    },
                    onNavigateToEventDetails = { eventId ->
                        backStack.add(Screen.EventDetails(eventId))
                    },
                    onNavigateToCategory = { categoryId, categoryName ->
                        backStack.add(Screen.CategoryEvents(categoryId, categoryName))
                    },
                    onNavigateToCreateEvent = {
                        backStack.add(Screen.CreateEvent)
                    },
                    onNavigateToTicketDetails = { ticketPublicId, eventTitle ->
                        backStack.add(Screen.TicketDetails(ticketPublicId, eventTitle))
                    },
                    onNavigateToOrderDetails = { orderId ->
                        backStack.add(Screen.OrderDetails(orderId))
                    },
                    onNavigateToScanner = {
                        backStack.add(Screen.TicketScanner)
                    },
                    onNavigateToAuth = { authViewModel.onIntent(AuthIntent.Logout) }
                )
            }

            entry<MainTab.Home> { renderMainTab(MainTab.Home) }
            entry<MainTab.Search> { renderMainTab(MainTab.Search) }
            entry<MainTab.Tickets> { renderMainTab(MainTab.Tickets) }
            entry<MainTab.Profile> { renderMainTab(MainTab.Profile) }
            entry<Screen.Main> { renderMainTab(MainTab.Home) }
            entry<MainTab> { route -> renderMainTab(route) }

            // === Каталог подій (EventCatalog.Api) ===
            entry<Screen.EventDetails> { route ->
                EventDetailsScreen(
                    eventId = route.eventId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onBookTickets = { eventId, eventPublicId, eventTitle ->
                        backStack.add(Screen.BookTickets(eventId, eventPublicId, eventTitle))
                    },
                    onViewReviews = { eventPublicId, eventTitle ->
                        backStack.add(Screen.EventReviews(eventPublicId, eventTitle))
                    },
                    onAddReview = { eventPublicId, eventTitle ->
                        backStack.add(Screen.AddReview(eventPublicId, eventTitle))
                    },
                    onManageTickets = { eventPublicId, eventTitle ->
                        backStack.add(Screen.ManageTicketTypes(eventPublicId, eventTitle))
                    },
                    onEditEvent = { eventId ->
                        backStack.add(Screen.EditEvent(eventId))
                    }
                )
            }

            entry<Screen.CategoryEvents> { route ->
                CategoryEventsScreen(
                    categoryId = route.categoryId,
                    categoryName = route.categoryName,
                    onBackClick = { backStack.removeLastOrNull() },
                    onEventClick = { eventId ->
                        backStack.add(Screen.EventDetails(eventId))
                    }
                )
            }

            entry<Screen.CreateEvent> {
                CreateEditEventScreen(
                    eventId = null,
                    onBackClick = { backStack.removeLastOrNull() },
                    onSavedSuccess = { backStack.removeLastOrNull() }
                )
            }

            entry<Screen.EditEvent> { route ->
                CreateEditEventScreen(
                    eventId = route.eventId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onSavedSuccess = { backStack.removeLastOrNull() }
                )
            }

            // === Бронювання та замовлення (Ticketing.Api) ===
            entry<Screen.BookTickets> { route ->
                BookTicketsScreen(
                    eventId = route.eventId,
                    eventPublicId = route.eventPublicId,
                    eventTitle = route.eventTitle,
                    onBackClick = { backStack.removeLastOrNull() },
                    onNavigateToCheckout = { reservationId ->
                        backStack.add(Screen.Checkout(reservationId))
                    }
                )
            }

            entry<Screen.Checkout> { route ->
                CheckoutScreen(
                    reservationId = route.reservationId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onPaymentSuccess = { orderId ->
                        backStack.add(Screen.OrderDetails(orderId))
                    },
                    onCancelReservation = { backStack.removeLastOrNull() }
                )
            }

            entry<Screen.OrderDetails> { route ->
                OrderDetailsScreen(
                    orderId = route.orderId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onTicketClick = { ticketPublicId, eventTitle ->
                        backStack.add(Screen.TicketDetails(ticketPublicId, eventTitle))
                    },
                    onNavigateToHome = {
                        backStack.replaceRoot(MainTab.Home)
                    }
                )
            }

            // === Квитки та валідація (Ticketing.Api) ===
            entry<Screen.TicketDetails> { route ->
                TicketDetailsScreen(
                    ticketPublicId = route.ticketPublicId,
                    eventTitle = route.eventTitle,
                    onBackClick = { backStack.removeLastOrNull() },
                    onAddReview = { eventPublicId, eventTitle, ticketPublicId ->
                        backStack.add(Screen.AddReview(eventPublicId, eventTitle, ticketPublicId))
                    }
                )
            }

            entry<Screen.TicketScanner> {
                TicketScannerScreen(
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }

            entry<Screen.ManageTicketTypes> { route ->
                ManageTicketTypesScreen(
                    eventPublicId = route.eventPublicId,
                    eventTitle = route.eventTitle,
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }

            // === Відгуки (Reviews Service) ===
            entry<Screen.EventReviews> { route ->
                EventReviewsScreen(
                    eventPublicId = route.eventPublicId,
                    eventTitle = route.eventTitle,
                    onBackClick = { backStack.removeLastOrNull() },
                    onAddReviewClick = { eventPublicId, eventTitle ->
                        backStack.add(Screen.AddReview(eventPublicId, eventTitle))
                    }
                )
            }

            entry<Screen.AddReview> { route ->
                AddReviewScreen(
                    eventPublicId = route.eventPublicId,
                    eventTitle = route.eventTitle,
                    ticketPublicId = route.ticketPublicId,
                    onBackClick = { backStack.removeLastOrNull() },
                    onReviewSubmitted = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}

private fun MutableList<NavKey>.replaceRoot(route: NavKey) {
    add(route)
    while (size > 1) {
        removeAt(0)
    }
}
