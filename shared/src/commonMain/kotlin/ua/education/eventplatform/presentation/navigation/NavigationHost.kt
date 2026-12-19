package ua.education.eventplatform.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import ua.education.eventplatform.domain.usecase.auth.ObserveUserAccessUseCase
import ua.education.eventplatform.presentation.screen.MainScreen
import ua.education.eventplatform.presentation.screen.SplashScreen
import ua.education.eventplatform.presentation.screen.defaultMainTab
import ua.education.eventplatform.presentation.screen.auth.AuthEffect
import ua.education.eventplatform.presentation.screen.auth.AuthIntent
import ua.education.eventplatform.presentation.screen.auth.AuthScreen
import ua.education.eventplatform.presentation.screen.auth.AuthViewModel
import ua.education.eventplatform.presentation.screen.booking.BookTicketsScreen
import ua.education.eventplatform.presentation.screen.booking.ManageTicketTypesScreen
import ua.education.eventplatform.presentation.screen.booking.OrderDetailsScreen
import ua.education.eventplatform.presentation.screen.booking.TicketDetailsScreen
import ua.education.eventplatform.presentation.screen.booking.TicketScannerScreen
import ua.education.eventplatform.presentation.screen.catalog.CategoryEventsScreen
import ua.education.eventplatform.presentation.screen.catalog.CreateEditEventScreen
import ua.education.eventplatform.presentation.screen.catalog.EventDetailsScreen
import ua.education.eventplatform.presentation.screen.management.PaymentsScreen
import ua.education.eventplatform.presentation.screen.management.UsersManagementScreen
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
            subclass(Screen.OrderDetails.serializer())
            subclass(Screen.TicketDetails.serializer())
            subclass(Screen.TicketScanner.serializer())
            subclass(Screen.ManageTicketTypes.serializer())
            subclass(Screen.EventReviews.serializer())
            subclass(Screen.AddReview.serializer())
            subclass(Screen.Payments.serializer())
            subclass(Screen.UsersManagement.serializer())
            subclass(MainTab.Home.serializer())
            subclass(MainTab.Search.serializer())
            subclass(MainTab.Tickets.serializer())
            subclass(MainTab.Management.serializer())
            subclass(MainTab.Profile.serializer())
        }
    }
}

@Composable
fun NavigationHost() {
    val backStack = rememberNavBackStack(navigationStateConfiguration, Screen.Splash)
    val isOnboardingCompleted: IsOnboardingCompletedUseCase = koinInject()
    val isUserAuthenticated: IsUserAuthenticatedUseCase = koinInject()
    val observeUserAccess: ObserveUserAccessUseCase = koinInject()
    val accessProfile by observeUserAccess().collectAsState()
    var authPromptReason by remember { mutableStateOf<String?>(null) }
    var pendingAuthRoute by remember { mutableStateOf<Screen?>(null) }

    val navigateBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        } else {
            backStack.replaceRoot(defaultMainTab(accessProfile))
        }
    }

    val requestAuth: (String?, Screen?) -> Unit = { reason, nextRoute ->
        authPromptReason = reason
        pendingAuthRoute = nextRoute
        if (backStack.lastOrNull() != Screen.Auth) {
            backStack.add(Screen.Auth)
        }
    }

    val dismissAuth: () -> Unit = {
        authPromptReason = null
        pendingAuthRoute = null
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        } else {
            backStack.replaceRoot(defaultMainTab(observeUserAccess().value))
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.lastOrNull() == Screen.Auth) {
                dismissAuth()
            } else if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryProvider = entryProvider {
            entry<Screen.Splash> {
                SplashScreen(
                    onSplashFinished = {
                        // Sync stored session if tokens exist; guests proceed directly to catalog
                        isUserAuthenticated()
                        backStack.replaceRoot(
                            if (!isOnboardingCompleted()) {
                                Screen.Onboarding
                            } else {
                                defaultMainTab(observeUserAccess().value)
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
                            OnboardingEffect.NavigateToMain ->
                                backStack.replaceRoot(defaultMainTab(observeUserAccess().value))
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
                            AuthEffect.NavigateToMain -> {
                                val targetRoute = pendingAuthRoute
                                authPromptReason = null
                                pendingAuthRoute = null
                                if (targetRoute != null) {
                                    if (backStack.lastOrNull() == Screen.Auth) {
                                        backStack.removeLastOrNull()
                                    }
                                    if (backStack.isEmpty()) {
                                        backStack.add(defaultMainTab(observeUserAccess().value))
                                    }
                                    backStack.add(targetRoute)
                                } else if (backStack.size > 1) {
                                    backStack.removeLastOrNull()
                                } else {
                                    backStack.replaceRoot(defaultMainTab(observeUserAccess().value))
                                }
                            }
                            AuthEffect.NavigateToAuth -> backStack.replaceRoot(Screen.Auth)
                            is AuthEffect.ShowError -> Unit // Shown inline via state.authError
                        }
                    }
                }

                AuthScreen(
                    state = state,
                    onIntent = authViewModel::onIntent,
                    promptMessage = authPromptReason,
                    onContinueAsGuest = dismissAuth
                )
            }
            val renderMainTab: @Composable (MainTab) -> Unit = { tab ->
                val authViewModel = koinViewModel<AuthViewModel>()
                LaunchedEffect(authViewModel) {
                    authViewModel.effects.collect { effect ->
                        when (effect) {
                            AuthEffect.NavigateToAuth -> {
                                authPromptReason = null
                                pendingAuthRoute = null
                                backStack.replaceRoot(defaultMainTab(observeUserAccess().value))
                            }
                            AuthEffect.NavigateToMain -> backStack.replaceRoot(defaultMainTab(observeUserAccess().value))
                            is AuthEffect.ShowError -> Unit
                        }
                    }
                }
                MainScreen(
                    currentTab = tab,
                    accessProfile = accessProfile,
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
                    onNavigateToPayments = {
                        backStack.add(Screen.Payments)
                    },
                    onNavigateToUsersManagement = {
                        backStack.add(Screen.UsersManagement)
                    },
                    onRequireAuth = { reason ->
                        requestAuth(reason, null)
                    },
                    onLogoutClick = { authViewModel.onIntent(AuthIntent.Logout) }
                )
            }

            entry<MainTab.Home> { renderMainTab(MainTab.Home) }
            entry<MainTab.Search> { renderMainTab(MainTab.Search) }
            entry<MainTab.Tickets> { renderMainTab(MainTab.Tickets) }
            entry<MainTab.Management> { renderMainTab(MainTab.Management) }
            entry<MainTab.Profile> { renderMainTab(MainTab.Profile) }
            entry<Screen.Main> { renderMainTab(defaultMainTab(accessProfile)) }
            entry<MainTab> { route -> renderMainTab(route) }

            // === Каталог подій (EventCatalog.Api) ===
            entry<Screen.EventDetails> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canBrowseCatalog,
                    requiredDescription = "Право products.read (GET /api/events/{id})",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack,
                    onSignInClick = { requestAuth(null, null) }
                ) {
                    EventDetailsScreen(
                        eventId = route.eventId,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onEditEvent = { eventId ->
                            backStack.add(Screen.EditEvent(eventId))
                        },
                        onBookTickets = { eventId, eventPublicId, eventTitle ->
                            val bookingRoute = Screen.BookTickets(eventId, eventPublicId, eventTitle)
                            if (accessProfile.isAuthenticated) {
                                backStack.add(bookingRoute)
                            } else {
                                requestAuth(
                                    "Увійдіть або зареєструйтесь, щоб оформити замовлення",
                                    bookingRoute
                                )
                            }
                        },
                        onOpenReviews = { eventPublicId, eventTitle ->
                            backStack.add(Screen.EventReviews(eventPublicId, eventTitle))
                        },
                        onManageTicketTypes = { eventPublicId, eventTitle ->
                            backStack.add(Screen.ManageTicketTypes(eventPublicId, eventTitle))
                        },
                        onCategoryClick = { categoryId, categoryName ->
                            backStack.add(Screen.CategoryEvents(categoryId, categoryName))
                        },
                        onRequireAuth = { reason ->
                            requestAuth(reason, null)
                        }
                    )
                }
            }

            entry<Screen.CategoryEvents> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canBrowseCatalog,
                    requiredDescription = "Право products.read (GET /api/events)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack,
                    onSignInClick = { requestAuth(null, null) }
                ) {
                    CategoryEventsScreen(
                        categoryId = route.categoryId,
                        categoryName = route.categoryName,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onEventClick = { eventId ->
                            backStack.add(Screen.EventDetails(eventId))
                        },
                        onRequireAuth = { reason ->
                            requestAuth(reason, null)
                        }
                    )
                }
            }

            entry<Screen.CreateEvent> {
                RequireAccess(
                    isAllowed = accessProfile.canCreateEvent,
                    requiredDescription = "Роль Admin + право products.write (POST /api/events)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    CreateEditEventScreen(
                        eventId = null,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onSavedSuccess = navigateBack
                    )
                }
            }

            entry<Screen.EditEvent> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canManageAnyEvent,
                    requiredDescription = "Роль Admin або Organizer + право products.write (PUT /api/events/{id})",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    CreateEditEventScreen(
                        eventId = route.eventId,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onSavedSuccess = navigateBack
                    )
                }
            }

            // === Бронювання та замовлення (Ticketing.Api) ===
            entry<Screen.BookTickets> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canBookTickets,
                    requiredDescription = if (accessProfile.isAuthenticated) {
                        "Право orders.write (POST /api/reservations)"
                    } else {
                        "Для оформлення замовлення необхідно увійти в акаунт."
                    },
                    accessProfile = accessProfile,
                    onBackClick = navigateBack,
                    onSignInClick = {
                        requestAuth("Увійдіть або зареєструйтесь, щоб оформити замовлення", null)
                    }
                ) {
                    BookTicketsScreen(
                        eventId = route.eventId,
                        eventPublicId = route.eventPublicId,
                        eventTitle = route.eventTitle,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onReservationCreated = { reservationId ->
                            if (backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                            backStack.add(Screen.OrderDetails(reservationId))
                        }
                    )
                }
            }

            entry<Screen.OrderDetails> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canViewOrders,
                    requiredDescription = if (accessProfile.isAuthenticated) {
                        "Право orders.read (GET /api/reservations/{id})"
                    } else {
                        "Для перегляду замовлень необхідно увійти в акаунт."
                    },
                    accessProfile = accessProfile,
                    onBackClick = navigateBack,
                    onSignInClick = {
                        requestAuth("Увійдіть в акаунт для перегляду замовлень", null)
                    }
                ) {
                    OrderDetailsScreen(
                        orderId = route.orderId,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onTicketClick = { ticketPublicId, eventTitle ->
                            backStack.add(Screen.TicketDetails(ticketPublicId, eventTitle))
                        },
                        onNavigateToHome = {
                            backStack.replaceRoot(defaultMainTab(accessProfile))
                        }
                    )
                }
            }

            // === Квитки та валідація (Ticketing.Api) ===
            entry<Screen.TicketDetails> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canViewOrders && accessProfile.canUseLocalStorage,
                    requiredDescription = if (accessProfile.isAuthenticated) {
                        "Право orders.read"
                    } else {
                        "Для перегляду квитків та локального сховища необхідно увійти в акаунт."
                    },
                    accessProfile = accessProfile,
                    onBackClick = navigateBack,
                    onSignInClick = {
                        requestAuth("Увійдіть в акаунт для доступу до квитків та локального сховища", null)
                    }
                ) {
                    TicketDetailsScreen(
                        ticketPublicId = route.ticketPublicId,
                        eventTitle = route.eventTitle,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onAddReview = { eventPublicId, eventTitle, ticketPublicId ->
                            backStack.add(Screen.AddReview(eventPublicId, eventTitle, ticketPublicId))
                        }
                    )
                }
            }

            entry<Screen.TicketScanner> {
                RequireAccess(
                    isAllowed = accessProfile.canScanTickets,
                    requiredDescription = "Роль Admin / Organizer / Manager + право orders.write (POST /api/tickets/{publicId}/use)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    TicketScannerScreen(
                        onBackClick = navigateBack
                    )
                }
            }

            entry<Screen.ManageTicketTypes> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canManageTicketTypes,
                    requiredDescription = "Право products.write (POST /api/ticket-types, PUT /api/ticket-types/{id}/price)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    ManageTicketTypesScreen(
                        eventPublicId = route.eventPublicId,
                        eventTitle = route.eventTitle,
                        onBackClick = navigateBack
                    )
                }
            }

            // === Відгуки (Reviews Service) ===
            entry<Screen.EventReviews> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canReadReviews,
                    requiredDescription = "Право reviews.read (GET /api/reviews)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    EventReviewsScreen(
                        eventPublicId = route.eventPublicId,
                        eventTitle = route.eventTitle,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onAddReviewClick = { eventPublicId, eventTitle ->
                            backStack.add(Screen.AddReview(eventPublicId, eventTitle))
                        }
                    )
                }
            }

            entry<Screen.AddReview> { route ->
                RequireAccess(
                    isAllowed = accessProfile.canWriteReviews,
                    requiredDescription = "Право reviews.write (POST /api/reviews)",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    AddReviewScreen(
                        eventPublicId = route.eventPublicId,
                        eventTitle = route.eventTitle,
                        ticketPublicId = route.ticketPublicId,
                        accessProfile = accessProfile,
                        onBackClick = navigateBack,
                        onReviewSubmitted = navigateBack
                    )
                }
            }

            // === Платежі та Адміністрування ===
            entry<Screen.Payments> {
                RequireAccess(
                    isAllowed = accessProfile.canAccessPayments,
                    requiredDescription = "Роль Admin / Manager + права payments.read / payments.process / payments.refund",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    PaymentsScreen(
                        accessProfile = accessProfile,
                        onBackClick = navigateBack
                    )
                }
            }

            entry<Screen.UsersManagement> {
                RequireAccess(
                    isAllowed = accessProfile.canManageUsers,
                    requiredDescription = "Роль Admin (GET /users, POST/DELETE /users/{id}/roles, DELETE /users/{id})",
                    accessProfile = accessProfile,
                    onBackClick = navigateBack
                ) {
                    UsersManagementScreen(
                        accessProfile = accessProfile,
                        onBackClick = navigateBack
                    )
                }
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
