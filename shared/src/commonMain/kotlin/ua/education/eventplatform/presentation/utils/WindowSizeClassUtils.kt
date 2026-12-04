package ua.education.eventplatform.presentation.utils

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.window.core.layout.WindowSizeClass

/**
 * Data class containing evaluated window size classification properties for adaptive layouts.
 */
@Immutable
data class AppWindowSizeInfo(
    val isCompactHeight: Boolean,
    val isExpanded: Boolean,
    val isMedium: Boolean,
    val isCompact: Boolean,
    val windowSizeClass: WindowSizeClass,
)

/**
 * Returns true if the window height is below the medium breakpoint (compact height / landscape phone).
 */
val WindowSizeClass.isCompactHeight: Boolean
    get() = !isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

/**
 * Returns true if the window width is expanded and height is not compact.
 */
val WindowSizeClass.isExpandedLayout: Boolean
    get() = isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND) && !isCompactHeight

/**
 * Returns true if the window width is medium and layout is not expanded.
 */
val WindowSizeClass.isMediumLayout: Boolean
    get() = isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND) && !isExpandedLayout

/**
 * Returns true if the layout is neither expanded nor medium.
 */
val WindowSizeClass.isCompactLayout: Boolean
    get() = !isExpandedLayout && !isMediumLayout

/**
 * Remembers and returns calculated [AppWindowSizeInfo] for adaptive layouts.
 */
@Composable
fun rememberAppWindowSizeInfo(
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass,
): AppWindowSizeInfo {
    return AppWindowSizeInfo(
        isCompactHeight = windowSizeClass.isCompactHeight,
        isExpanded = windowSizeClass.isExpandedLayout,
        isMedium = windowSizeClass.isMediumLayout,
        isCompact = windowSizeClass.isCompactLayout,
        windowSizeClass = windowSizeClass,
    )
}
