package ua.education.eventplatform.presentation.screen.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneBadgeTone
import ua.education.eventplatform.presentation.components.NocturneCircleIconButton
import ua.education.eventplatform.presentation.components.NocturneStatusPill
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.components.userInitials
import ua.education.eventplatform.presentation.theme.LocalThemeController
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    accessProfile: UserAccessProfile,
    onCreateEventClick: () -> Unit,
    onScannerClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onUsersManagementClick: () -> Unit,
    onSignInClick: () -> Unit = {},
    onLogoutClick: () -> Unit
) {
    val windowInfo = rememberAppWindowSizeInfo()
    val isExpanded = windowInfo.isExpanded
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors
    val themeController = LocalThemeController.current
    val hasManagementTools = accessProfile.canCreateEvent ||
        accessProfile.canScanTickets ||
        accessProfile.canAccessPayments ||
        accessProfile.canManageUsers

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .padding(
                    horizontal = if (isExpanded) 32.dp else 16.dp,
                    vertical = if (isExpanded) 32.dp else 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (isExpanded) 24.dp else 16.dp)
        ) {
            // Identity Card
            NocturneSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (isExpanded) 24.dp else 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isExpanded) 64.dp else 56.dp)
                                .clip(CircleShape)
                                .background(scheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userInitials(accessProfile.displayName),
                                style = if (isExpanded) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                                color = scheme.onPrimaryContainer
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = accessProfile.displayName,
                                    style = if (isExpanded) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                                    color = scheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                NocturneStatusPill(
                                    text = accessProfile.primaryRoleLabel,
                                    tone = NocturneBadgeTone.Tertiary
                                )
                            }
                            val subtitleText = accessProfile.email?.takeIf { it.isNotBlank() }
                                ?: if (!accessProfile.isAuthenticated) {
                                    "Перегляд каталогу та пошук доступні без входу"
                                } else {
                                    null
                                }
                            subtitleText?.let { subtitle ->
                                Text(
                                    text = subtitle,
                                    style = if (isExpanded) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
                                    color = scheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    if (isExpanded) {
                        if (accessProfile.isAuthenticated) {
                            Button(
                                onClick = onLogoutClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.errorContainer,
                                    contentColor = scheme.onErrorContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Вийти",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        } else {
                            Button(
                                onClick = onSignInClick,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = scheme.primary,
                                    contentColor = scheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Увійти",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    } else {
                        NocturneCircleIconButton(
                            icon = if (themeController.isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Перемкнути тему",
                            onClick = themeController.onToggleTheme
                        )
                    }
                }
            }

            if (!accessProfile.isAuthenticated) {
                NocturneSurfaceCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = scheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isExpanded) 24.dp else 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Авторизація відкриває додаткові можливості",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        ProfileOptionRow(
                            icon = Icons.Default.ConfirmationNumber,
                            iconTint = scheme.primary,
                            title = "Оформлення замовлень та перегляд квитків",
                            bordered = !isExpanded,
                            onClick = onSignInClick
                        )
                        ProfileOptionRow(
                            icon = Icons.Default.Bookmark,
                            iconTint = scheme.secondary,
                            title = "Локальне сховище збережених подій офлайн",
                            bordered = !isExpanded,
                            onClick = onSignInClick
                        )
                        Button(
                            onClick = onSignInClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = scheme.primary,
                                contentColor = scheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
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

            // Two-Column Grid on Desktop / Stacked Sections on Mobile
            if (!accessProfile.isAuthenticated) {
                // Guest state is rendered above
            } else if (isExpanded) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    if (accessProfile.canViewOrders) {
                        ProfileDesktopSectionCard(
                            title = "Мої активності",
                            modifier = Modifier.weight(1f)
                        ) {
                            ProfileOptionRow(
                                icon = Icons.Default.ConfirmationNumber,
                                iconTint = scheme.primary,
                                title = if (accessProfile.canViewAllOrders) {
                                    "Усі квитки та замовлення"
                                } else {
                                    "Мої квитки та замовлення"
                                },
                                bordered = false,
                                onClick = onOrdersClick
                            )
                        }
                    }

                    if (hasManagementTools) {
                        ProfileDesktopSectionCard(
                            title = "Інструменти керування",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (accessProfile.canCreateEvent) {
                                ProfileOptionRow(
                                    icon = Icons.Default.AddCircle,
                                    iconTint = scheme.primary,
                                    title = "Створити нову подію",
                                    bordered = false,
                                    onClick = onCreateEventClick
                                )
                            }
                            if (accessProfile.canScanTickets) {
                                ProfileOptionRow(
                                    icon = Icons.Default.QrCodeScanner,
                                    iconTint = extended.success,
                                    title = "Сканер квитків на вході",
                                    bordered = false,
                                    onClick = onScannerClick
                                )
                            }
                            if (accessProfile.canAccessPayments) {
                                ProfileOptionRow(
                                    icon = Icons.Default.Payments,
                                    iconTint = scheme.tertiary,
                                    title = "Платежі та виплати",
                                    bordered = false,
                                    onClick = onPaymentsClick
                                )
                            }
                            if (accessProfile.canManageUsers) {
                                ProfileOptionRow(
                                    icon = Icons.Default.ManageAccounts,
                                    iconTint = scheme.secondary,
                                    title = "Користувачі та ролі",
                                    bordered = false,
                                    onClick = onUsersManagementClick
                                )
                            }
                        }
                    }
                }
            } else {
                if (accessProfile.canViewOrders) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Мої активності",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        ProfileOptionRow(
                            icon = Icons.Default.ConfirmationNumber,
                            iconTint = scheme.primary,
                            title = if (accessProfile.canViewAllOrders) {
                                "Усі квитки та замовлення"
                            } else {
                                "Мої квитки та замовлення"
                            },
                            bordered = true,
                            onClick = onOrdersClick
                        )
                    }
                }

                if (hasManagementTools) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Доступні інструменти керування",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onSurface
                        )
                        if (accessProfile.canCreateEvent) {
                            ProfileOptionRow(
                                icon = Icons.Default.AddCircle,
                                iconTint = scheme.primary,
                                title = "Створити нову подію",
                                bordered = true,
                                onClick = onCreateEventClick
                            )
                        }
                        if (accessProfile.canScanTickets) {
                            ProfileOptionRow(
                                icon = Icons.Default.QrCodeScanner,
                                iconTint = extended.success,
                                title = "Сканер квитків",
                                bordered = true,
                                onClick = onScannerClick
                            )
                        }
                        if (accessProfile.canAccessPayments) {
                            ProfileOptionRow(
                                icon = Icons.Default.Payments,
                                iconTint = scheme.tertiary,
                                title = "Платежі та виплати",
                                bordered = true,
                                onClick = onPaymentsClick
                            )
                        }
                        if (accessProfile.canManageUsers) {
                            ProfileOptionRow(
                                icon = Icons.Default.ManageAccounts,
                                iconTint = scheme.secondary,
                                title = "Користувачі та ролі",
                                bordered = true,
                                onClick = onUsersManagementClick
                            )
                        }
                    }
                }

                // Isolated bottom Logout CTA on mobile
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onLogoutClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.errorContainer,
                        contentColor = scheme.onErrorContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Вийти з акаунта",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDesktopSectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    NocturneSurfaceCard(
        modifier = modifier,
        containerColor = scheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onSurface
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun ProfileOptionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    bordered: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = if (bordered) RoundedCornerShape(16.dp) else RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = scheme.surfaceContainer,
        border = if (bordered) BorderStroke(1.dp, scheme.outlineVariant) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
