package ua.education.eventplatform.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.presentation.theme.DarkPrimaryContainer
import ua.education.eventplatform.presentation.theme.DarkSecondaryContainer
import ua.education.eventplatform.presentation.theme.DarkSurfaceContainerLowest
import ua.education.eventplatform.presentation.theme.DarkTertiary
import ua.education.eventplatform.presentation.theme.NocturneTheme
import ua.education.eventplatform.presentation.theme.PulseCoral
import ua.education.eventplatform.presentation.utils.localizedEventStatus
import ua.education.eventplatform.presentation.utils.localizedReservationStatus
import ua.education.eventplatform.presentation.utils.localizedTicketStatus
import kotlin.math.abs

enum class NocturneBadgeTone {
    Success,
    Warning,
    Error,
    Primary,
    Secondary,
    Tertiary,
    Neutral
}

@Composable
fun NocturneStatusPill(
    text: String,
    tone: NocturneBadgeTone,
    modifier: Modifier = Modifier
) {
    val extended = NocturneTheme.colors
    val scheme = MaterialTheme.colorScheme
    val (bg, fg) = when (tone) {
        NocturneBadgeTone.Success -> extended.successContainer to extended.onSuccessContainer
        NocturneBadgeTone.Warning -> extended.warningContainer to extended.onWarningContainer
        NocturneBadgeTone.Error -> scheme.errorContainer to scheme.onErrorContainer
        NocturneBadgeTone.Primary -> scheme.primary to scheme.onPrimary
        NocturneBadgeTone.Secondary -> scheme.secondaryContainer to scheme.onSecondaryContainer
        NocturneBadgeTone.Tertiary -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        NocturneBadgeTone.Neutral -> scheme.surfaceContainerHigh to scheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun eventStatusTone(status: String): NocturneBadgeTone = when (status.lowercase()) {
    "published", "open", "active" -> NocturneBadgeTone.Success
    "draft", "low", "held", "pending" -> NocturneBadgeTone.Warning
    "cancelled", "canceled", "soldout", "expired" -> NocturneBadgeTone.Error
    "finished" -> NocturneBadgeTone.Neutral
    else -> NocturneBadgeTone.Primary
}

fun ticketStatusTone(status: String): NocturneBadgeTone = when (status.lowercase()) {
    "valid", "active", "confirmed", "published" -> NocturneBadgeTone.Success
    "used", "finished" -> NocturneBadgeTone.Neutral
    "refunded", "cancelled", "canceled", "expired" -> NocturneBadgeTone.Error
    else -> NocturneBadgeTone.Warning
}

fun reservationStatusTone(status: String): NocturneBadgeTone = when (status.lowercase()) {
    "confirmed" -> NocturneBadgeTone.Success
    "held", "pending" -> NocturneBadgeTone.Warning
    "expired", "cancelled", "canceled" -> NocturneBadgeTone.Error
    else -> NocturneBadgeTone.Neutral
}

fun eventStatusLabel(status: String): String = when (status.lowercase()) {
    "published" -> "Відкрито"
    else -> localizedEventStatus(status)
}

fun ticketStatusLabel(status: String): String = when (status.lowercase()) {
    "valid" -> "Активний"
    else -> localizedTicketStatus(status)
}

fun reservationStatusLabel(status: String): String = localizedReservationStatus(status)

@Composable
fun categoryAccentColor(categoryName: String, categoryId: Long = 0L): Color {
    val scheme = MaterialTheme.colorScheme
    val seed = if (categoryId != 0L) abs(categoryId.toInt()) else abs(categoryName.hashCode())
    return when (seed % 3) {
        0 -> scheme.primary
        1 -> scheme.tertiary
        else -> scheme.secondary
    }
}

@Composable
fun NocturneCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    enabled: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (isAccent) scheme.primaryContainer else scheme.surfaceContainer
    val contentColor = if (isAccent) scheme.onPrimaryContainer else scheme.onSurface
    val border = if (isAccent) null else BorderStroke(1.dp, scheme.outlineVariant)

    Surface(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = CircleShape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.5f),
        border = border
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) contentColor else contentColor.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun NocturneFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val bg = if (selected) scheme.primary else scheme.surfaceContainer
    val fg = if (selected) scheme.onPrimary else scheme.onSurface
    val border = if (selected) null else BorderStroke(1.dp, scheme.outlineVariant)

    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = bg,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NocturneTagChip(
    label: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = scheme.surfaceContainerHigh
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = scheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun NocturneMonoPricePill(
    text: String,
    highlighted: Boolean = false,
    onHero: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NocturneTheme.colors
    val (bg, fg) = when {
        onHero -> extended.heroPriceContainer to extended.heroPriceOnContainer
        highlighted -> scheme.primary to scheme.onPrimary
        else -> scheme.surfaceContainerHigh to scheme.onSurface
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg
    ) {
        Text(
            text = text,
            style = NocturneTheme.monoStyle,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun NocturneAttributeCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    subtitle: String? = null
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = scheme.surfaceContainer,
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = label,
                    style = if (icon != null) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NocturneHeroBackdrop(
    seed: Long,
    height: Dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val variant = abs(seed.toInt()) % 3
    val gradientColors = when (variant) {
        0 -> listOf(
            Color(0xFF2B123F),
            PulseCoral.copy(alpha = 0.72f),
            Color(0xFF1A1333)
        )
        1 -> listOf(
            Color(0xFF14183E),
            DarkTertiary.copy(alpha = 0.65f),
            Color(0xFF18122E)
        )
        else -> listOf(
            Color(0xFF2B1A26),
            DarkSecondaryContainer.copy(alpha = 0.60f),
            Color(0xFF18122B)
        )
    }
    val glowColor = when (variant) {
        0 -> DarkPrimaryContainer.copy(alpha = 0.35f)
        1 -> DarkTertiary.copy(alpha = 0.32f)
        else -> DarkSecondaryContainer.copy(alpha = 0.30f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 600f)
                )
            )
    ) {
        // Atmospheric radial glow matching Nocturne Pulse stage lighting
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(700f, 80f),
                        radius = 520f
                    )
                )
        )
        // Bottom dark scrim guaranteeing high-contrast legibility in both themes
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            DarkSurfaceContainerLowest.copy(alpha = 0.28f),
                            DarkSurfaceContainerLowest.copy(alpha = 0.92f)
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun NocturneSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    selected: Boolean = false,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val actualBg = if (selected) scheme.surfaceContainerHigh else containerColor
    val border = if (selected) {
        BorderStroke(2.dp, scheme.primary)
    } else {
        BorderStroke(1.dp, scheme.outlineVariant)
    }
    val clickModifier = if (onClick != null) {
        Modifier.clip(shape).clickable(onClick = onClick)
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.then(clickModifier),
        shape = shape,
        color = actualBg,
        border = border
    ) {
        content()
    }
}

fun userInitials(displayName: String): String {
    val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        parts.size == 1 && parts[0].length >= 2 -> parts[0].take(2).uppercase()
        parts.size == 1 -> parts[0].uppercase()
        else -> "EP"
    }
}
