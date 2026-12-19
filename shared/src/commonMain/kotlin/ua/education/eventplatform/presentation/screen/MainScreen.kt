package ua.education.eventplatform.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalActivity
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.widthIn
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneCircleIconButton
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.navigation.MainTab
import ua.education.eventplatform.presentation.screen.main.HomeScreen
import ua.education.eventplatform.presentation.screen.main.ProfileScreen
import ua.education.eventplatform.presentation.screen.main.SearchScreen
import ua.education.eventplatform.presentation.screen.main.TicketsScreen
import ua.education.eventplatform.presentation.screen.management.ManagementScreen
import ua.education.eventplatform.presentation.theme.LocalThemeController
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

fun allowedMainTabs(accessProfile: UserAccessProfile): List<MainTab> {
    return buildList {
        if (accessProfile.canBrowseCatalog) {
            add(MainTab.Home)
            add(MainTab.Search)
        }
        if (accessProfile.canViewOrders || !accessProfile.isAuthenticated) {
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

private fun MainTab.filledIcon(): ImageVector = when (this) {
    MainTab.Home -> Icons.Filled.Home
    MainTab.Search -> Icons.Filled.Search
    MainTab.Tickets -> Icons.Filled.LocalActivity
    MainTab.Management -> Icons.Filled.AdminPanelSettings
    MainTab.Profile -> Icons.Filled.Person
}

private fun MainTab.outlinedIcon(): ImageVector = when (this) {
    MainTab.Home -> Icons.Outlined.Home
    MainTab.Search -> Icons.Outlined.Search
    MainTab.Tickets -> Icons.Outlined.LocalActivity
    MainTab.Management -> Icons.Outlined.AdminPanelSettings
    MainTab.Profile -> Icons.Outlined.Person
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
    onRequireAuth: (String?) -> Unit,
    onLogoutClick: () -> Unit
) {
    val visibleTabs = allowedMainTabs(accessProfile)
    val effectiveTab = if (currentTab in visibleTabs) currentTab else defaultMainTab(accessProfile)
    val windowSizeInfo = rememberAppWindowSizeInfo()
    val useNavigationRail = windowSizeInfo.isExpanded || windowSizeInfo.isMedium
    val themeController = LocalThemeController.current

    val contentBlock: @Composable () -> Unit = {
        when (effectiveTab) {
            is MainTab.Home -> HomeScreen(
                accessProfile = accessProfile,
                onEventClick = onNavigateToEventDetails,
                onCategoryClick = onNavigateToCategory,
                onCreateEventClick = onNavigateToCreateEvent,
                onRequireAuth = onRequireAuth
            )
            is MainTab.Search -> SearchScreen(
                accessProfile = accessProfile,
                onEventClick = onNavigateToEventDetails,
                onCategoryClick = onNavigateToCategory,
                onRequireAuth = onRequireAuth
            )
            is MainTab.Tickets -> if (accessProfile.isAuthenticated && accessProfile.canViewOrders) {
                TicketsScreen(
                    accessProfile = accessProfile,
                    onTicketClick = onNavigateToTicketDetails,
                    onOrderClick = onNavigateToOrderDetails,
                    onScanClick = onNavigateToScanner
                )
            } else {
                GuestTicketsAuthGate(
                    onSignInClick = {
                        onRequireAuth("Увійдіть в акаунт для доступу до замовлень та локального сховища")
                    }
                )
            }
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
                onSignInClick = { onRequireAuth(null) },
                onLogoutClick = onLogoutClick
            )
        }
    }

    if (useNavigationRail) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                NocturneNavigationRail(
                    tabs = visibleTabs,
                    selectedTab = effectiveTab,
                    isDarkTheme = themeController.isDarkTheme,
                    onTabSelected = onTabSelected,
                    onToggleTheme = themeController.onToggleTheme
                )
                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    contentBlock()
                }
            }
        }
    } else {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NocturneBottomNavigationBar(
                    tabs = visibleTabs,
                    selectedTab = effectiveTab,
                    onTabSelected = onTabSelected
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                contentBlock()
            }
        }
    }
}

@Composable
private fun NocturneNavigationRail(
    tabs: List<MainTab>,
    selectedTab: MainTab,
    isDarkTheme: Boolean,
    onTabSelected: (MainTab) -> Unit,
    onToggleTheme: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(88.dp)
            .fillMaxHeight()
            .background(scheme.surfaceContainerLow)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 24.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Nocturne Pulse Brand Mark
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(16.dp),
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.ConfirmationNumber,
                        contentDescription = "EventPlatform",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(32.dp)
                                .clip(CircleShape)
                                .background(if (selected) scheme.primary else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.filledIcon() else tab.outlinedIcon(),
                                contentDescription = tab.title,
                                tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        NocturneCircleIconButton(
            icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
            contentDescription = "Перемкнути тему",
            onClick = onToggleTheme
        )
    }
}

@Composable
private fun NocturneBottomNavigationBar(
    tabs: List<MainTab>,
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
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
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .height(28.dp)
                                .clip(CircleShape)
                                .background(if (selected) scheme.primary else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.filledIcon() else tab.outlinedIcon(),
                                contentDescription = tab.title,
                                tint = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuestTicketsAuthGate(
    onSignInClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        NocturneSurfaceCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = scheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "Потрібна авторизація",
                    style = MaterialTheme.typography.headlineSmall,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Увійдіть або створіть акаунт, щоб оформлювати замовлення, переглядати куплені квитки та користуватися локальним сховищем збережених подій.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onSignInClick,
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
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Увійти / Зареєструватися",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
