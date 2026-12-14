package ua.education.eventplatform.presentation.screen.management

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCodeScanner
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
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.presentation.components.NocturneSurfaceCard
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@Composable
fun ManagementScreen(
    accessProfile: UserAccessProfile,
    onCreateEventClick: () -> Unit,
    onScannerClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onUsersManagementClick: () -> Unit
) {
    val windowInfo = rememberAppWindowSizeInfo()
    val isExpanded = windowInfo.isExpanded
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Панель керування",
                    style = if (isExpanded) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.displayMedium,
                    color = scheme.onSurface
                )
                Text(
                    text = "Інструменти організатора, контролю входу та адміністрування",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant
                )
            }

            if (accessProfile.canCreateEvent || accessProfile.canManageAnyEvent || accessProfile.canManageTicketTypes) {
                ManagementSectionCard(title = "Каталог подій") {
                    if (accessProfile.canCreateEvent) {
                        ManagementActionRow(
                            icon = Icons.Default.AddCircle,
                            iconTint = scheme.primary,
                            title = "Створити нову подію",
                            onClick = onCreateEventClick
                        )
                    } else {
                        Text(
                            text = "Редагування власних подій та керування типами квитків доступне на сторінці деталей події.",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (accessProfile.canScanTickets || accessProfile.canViewAllOrders) {
                ManagementSectionCard(title = "Квитки та контроль входу") {
                    if (accessProfile.canScanTickets) {
                        ManagementActionRow(
                            icon = Icons.Default.QrCodeScanner,
                            iconTint = extended.success,
                            title = "Сканер контролю квитків",
                            onClick = onScannerClick
                        )
                    }
                    if (accessProfile.canViewAllOrders) {
                        ManagementActionRow(
                            icon = Icons.Default.ConfirmationNumber,
                            iconTint = scheme.primary,
                            title = "Усі замовлення платформи",
                            onClick = onOrdersClick
                        )
                    }
                }
            }

            if (accessProfile.canAccessPayments) {
                ManagementSectionCard(title = "Фінанси та платежі") {
                    ManagementActionRow(
                        icon = Icons.Default.Payments,
                        iconTint = scheme.tertiary,
                        title = "Керування платежами та поверненнями",
                        onClick = onPaymentsClick
                    )
                }
            }

            if (accessProfile.canManageUsers) {
                ManagementSectionCard(title = "Користувачі та ролі") {
                    ManagementActionRow(
                        icon = Icons.Default.ManageAccounts,
                        iconTint = scheme.secondary,
                        title = "Користувачі та призначення ролей",
                        onClick = onUsersManagementClick
                    )
                }
            }
        }
    }
}

@Composable
private fun ManagementSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    NocturneSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = scheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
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
private fun ManagementActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = scheme.surfaceContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant)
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
                    color = scheme.onSurface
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
