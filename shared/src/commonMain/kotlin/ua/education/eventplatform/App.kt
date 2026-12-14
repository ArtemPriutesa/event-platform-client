package ua.education.eventplatform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import ua.education.eventplatform.presentation.navigation.NavigationHost
import ua.education.eventplatform.presentation.theme.AppTheme

@Composable
fun App() {
    var isDarkTheme by rememberSaveable { mutableStateOf(true) }

    AppTheme(
        darkTheme = isDarkTheme,
        onToggleTheme = { isDarkTheme = !isDarkTheme }
    ) {
        NavigationHost()
    }
}
