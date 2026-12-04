package ua.education.eventplatform.presentation.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.navigation.MainTab
import ua.education.eventplatform.presentation.screen.main.HomeScreen
import ua.education.eventplatform.presentation.screen.main.ProfileScreen
import ua.education.eventplatform.presentation.screen.main.SearchScreen
import ua.education.eventplatform.presentation.screen.main.TicketsScreen
import ua.education.eventplatform.presentation.screen.management.ManagementScreen

fun allowedMainTabs(accessProfile: UserAccessProfile): List<MainTab> {
    return buildList {
        if (accessProfile.canBrowseCatalog) {
            add(MainTab.Home)
            add(MainTab.Search)
        }
        if (accessProfile.canViewOrders) {
            add(MainTab.Tickets)
        }
        if (accessProfile.canAccessManagement) {
            add(MainTab.Management)
        }
        add(MainTab.Profile)
    }
}

fun defaultMainTab(accessProfile: UserAccessProfile): MainTab {
    return allowedMainTabs(accessProfile).firstOrNull() ?: MainTab.Profile
}

private fun MainTab.icon(): ImageVector = when (this) {
    MainTab.Home -> Icons.Default.Home
    MainTab.Search -> Icons.Default.Search
    MainTab.Tickets -> Icons.Default.ConfirmationNumber
    MainTab.Management -> Icons.Default.AdminPanelSettings
    MainTab.Profile -> Icons.Default.Person
}

@Composable
fun MainScreen(
    currentTab: MainTab,
    accessProfile: UserAccessProfile,
    onTabSelected: (MainTab) -> Unit,
    onNavigateToEventDetails: (Long) -> Unit,
    onNavigateToCategory: (Long, String) -> Unit,
    onNavigateToCreateEvent: () -> Unit,
    onNavigateToTicketDetails: (String, String) -> Unit,
    onNavigateToOrderDetails: (Long) -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToUsersManagement: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    val visibleTabs = allowedMainTabs(accessProfile)
    val effectiveTab = if (currentTab in visibleTabs) currentTab else defaultMainTab(accessProfile)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                visibleTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = effectiveTab == tab,
                        onClick = { onTabSelected(tab) },
                        icon = { Icon(imageVector = tab.icon(), contentDescription = tab.title) },
                        label = { Text(tab.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (effectiveTab) {
                is MainTab.Home -> HomeScreen(
                    accessProfile = accessProfile,
                    onEventClick = onNavigateToEventDetails,
                    onCategoryClick = onNavigateToCategory,
                    onCreateEventClick = onNavigateToCreateEvent
                )
                is MainTab.Search -> SearchScreen(
                    accessProfile = accessProfile,
                    onEventClick = onNavigateToEventDetails,
                    onCategoryClick = onNavigateToCategory
                )
                is MainTab.Tickets -> TicketsScreen(
                    accessProfile = accessProfile,
                    onTicketClick = onNavigateToTicketDetails,
                    onOrderClick = onNavigateToOrderDetails,
                    onScanClick = onNavigateToScanner
                )
                is MainTab.Management -> ManagementScreen(
                    accessProfile = accessProfile,
                    onCreateEventClick = onNavigateToCreateEvent,
                    onScannerClick = onNavigateToScanner,
                    onOrdersClick = { onTabSelected(MainTab.Tickets) },
                    onPaymentsClick = onNavigateToPayments,
                    onUsersManagementClick = onNavigateToUsersManagement
                )
                is MainTab.Profile -> ProfileScreen(
                    accessProfile = accessProfile,
                    onCreateEventClick = onNavigateToCreateEvent,
                    onScannerClick = onNavigateToScanner,
                    onOrdersClick = { onTabSelected(MainTab.Tickets) },
                    onPaymentsClick = onNavigateToPayments,
                    onUsersManagementClick = onNavigateToUsersManagement,
                    onLogoutClick = onNavigateToAuth
                )
            }
        }
    }
}
