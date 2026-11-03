package ua.education.eventplatform.presentation.navigation

import kotlinx.serialization.Serializable
import androidx.navigation3.runtime.NavKey

@Serializable
sealed interface AppRoute : NavKey

@Serializable
sealed interface Screen : AppRoute {
    @Serializable
    data object Splash : Screen
    @Serializable
    data object Onboarding : Screen
    @Serializable
    data object Auth : Screen
}

@Serializable
sealed interface MainTab : AppRoute {
    val title: String

    @Serializable
    data object Home : MainTab { override val title = "Main" }
    @Serializable
    data object Search : MainTab { override val title = "Search" }
    @Serializable
    data object Tickets : MainTab { override val title = "Tickets" }
    @Serializable
    data object Profile : MainTab { override val title = "Profile" }
}
