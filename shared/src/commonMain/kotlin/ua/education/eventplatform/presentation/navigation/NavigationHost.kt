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
import ua.education.eventplatform.presentation.screen.MainScreen
import ua.education.eventplatform.presentation.screen.SplashScreen
import ua.education.eventplatform.presentation.screen.auth.AuthEffect
import ua.education.eventplatform.presentation.screen.auth.AuthScreen
import ua.education.eventplatform.presentation.screen.auth.AuthViewModel
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingEffect
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingPagerScreen
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingViewModel

private val navigationStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(AppRoute::class, AppRoute.serializer())
        }
    }
}

@Composable
fun NavigationHost() {
    val backStack = rememberNavBackStack(navigationStateConfiguration, Screen.Splash)
    val isOnboardingCompleted: IsOnboardingCompletedUseCase = koinInject()

    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Screen.Splash> {
                SplashScreen(
                    onSplashFinished = {
                        backStack.replaceRoot(
                            if (isOnboardingCompleted()) Screen.Auth else Screen.Onboarding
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
                        }
                    }
                }

                AuthScreen(state = state, onIntent = authViewModel::onIntent)
            }
            entry<MainTab> { tab ->
                MainScreen(
                    currentTab = tab,
                    onTabSelected = { selectedTab ->
                        if (selectedTab != tab) {
                            backStack.removeLastOrNull()
                            backStack.add(selectedTab)
                        }
                    }
                )
            }
        }
    )
}

private fun MutableList<NavKey>.replaceRoot(route: NavKey) {
    clear()
    add(route)
}
