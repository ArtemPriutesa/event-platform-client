package ua.education.eventplatform.presentation.screen.management

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile

@Composable
fun ManagementScreen(
    accessProfile: UserAccessProfile,
    onCreateEventClick: () -> Unit,
    onScannerClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onPaymentsClick: () -> Unit,
    onUsersManagementClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Панель керування",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // === Каталог подій (EventCatalog.Api) ===
        if (accessProfile.canCreateEvent || accessProfile.canManageAnyEvent || accessProfile.canManageTicketTypes) {
            ManagementSectionTitle("Каталог подій")
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column {
                    if (accessProfile.canCreateEvent) {
                        ManagementActionRow(
                            icon = Icons.Default.AddCircle,
                            title = "Створити нову подію",
                            subtitle = "",
                            onClick = onCreateEventClick
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Редагування власних подій та керування типами квитків доступне на сторінці деталей події.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // === Квитки та замовлення (Ticketing.Api) ===
        if (accessProfile.canScanTickets || accessProfile.canViewAllOrders) {
            ManagementSectionTitle("Квитки та контроль входу")
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column {
                    if (accessProfile.canScanTickets) {
                        ManagementActionRow(
                            icon = Icons.Default.QrCodeScanner,
                            title = "Сканер контролю квитків",
                            subtitle = "",
                            onClick = onScannerClick
                        )
                    }
                    if (accessProfile.canScanTickets && accessProfile.canViewAllOrders) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    }
                    if (accessProfile.canViewAllOrders) {
                        ManagementActionRow(
                            icon = Icons.Default.ConfirmationNumber,
                            title = "Усі замовлення платформи",
                            subtitle = "",
                            onClick = onOrdersClick
                        )
                    }
                }
            }
        }

        // === Платежі (Payments.Api) ===
        if (accessProfile.canAccessPayments) {
            ManagementSectionTitle("Фінанси та платежі")
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ManagementActionRow(
                    icon = Icons.Default.Payments,
                    title = "Керування платежами та поверненнями",
                    subtitle = "",
                    onClick = onPaymentsClick
                )
            }
        }

        // === Користувачі та ролі ===
        if (accessProfile.canManageUsers) {
            ManagementSectionTitle("Користувачі та ролі")
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                ManagementActionRow(
                    icon = Icons.Default.ManageAccounts,
                    title = "Користувачі та призначення ролей",
                    subtitle = "",
                    onClick = onUsersManagementClick
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ManagementSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun ManagementActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
