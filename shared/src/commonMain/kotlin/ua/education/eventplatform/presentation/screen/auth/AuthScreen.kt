package ua.education.eventplatform.presentation.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import eventplatform.shared.generated.resources.Res
import eventplatform.shared.generated.resources.app_name
import eventplatform.shared.generated.resources.app_tagline
import eventplatform.shared.generated.resources.auth_continue_as_guest
import eventplatform.shared.generated.resources.auth_create_account
import eventplatform.shared.generated.resources.auth_email_label
import eventplatform.shared.generated.resources.auth_email_or_username_label
import eventplatform.shared.generated.resources.auth_error_email
import eventplatform.shared.generated.resources.auth_error_password_digit
import eventplatform.shared.generated.resources.auth_error_password_length
import eventplatform.shared.generated.resources.auth_error_password_lowercase
import eventplatform.shared.generated.resources.auth_error_password_uppercase
import eventplatform.shared.generated.resources.auth_error_required
import eventplatform.shared.generated.resources.auth_feature_discover
import eventplatform.shared.generated.resources.auth_feature_organize
import eventplatform.shared.generated.resources.auth_feature_tickets
import eventplatform.shared.generated.resources.auth_hide_password
import eventplatform.shared.generated.resources.auth_login_button
import eventplatform.shared.generated.resources.auth_name_label
import eventplatform.shared.generated.resources.auth_password_label
import eventplatform.shared.generated.resources.auth_password_requirements
import eventplatform.shared.generated.resources.auth_show_password
import eventplatform.shared.generated.resources.auth_sign_in_title
import eventplatform.shared.generated.resources.auth_signup_title
import eventplatform.shared.generated.resources.auth_switch_to_login
import eventplatform.shared.generated.resources.auth_switch_to_register
import eventplatform.shared.generated.resources.auth_tab_login
import eventplatform.shared.generated.resources.auth_tab_register
import org.jetbrains.compose.resources.stringResource

import ua.education.eventplatform.presentation.utils.rememberAppWindowSizeInfo

@Composable
fun AuthScreen(
    state: AuthState,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String? = null,
    onContinueAsGuest: (() -> Unit)? = null,
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
) {
    val passwordFocusRequester = remember { FocusRequester() }
    val colors = MaterialTheme.colorScheme

    val windowSizeInfo = rememberAppWindowSizeInfo(windowSizeClass)

    Scaffold(containerColor = colors.background) { innerPadding ->
        when {
            windowSizeInfo.isExpanded -> {
                AuthExpandedLayout(
                    state = state,
                    passwordFocusRequester = passwordFocusRequester,
                    onIntent = onIntent,
                    promptMessage = promptMessage,
                    onContinueAsGuest = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            windowSizeInfo.isCompactHeight -> {
                AuthCompactHeightLayout(
                    state = state,
                    passwordFocusRequester = passwordFocusRequester,
                    onIntent = onIntent,
                    promptMessage = promptMessage,
                    onContinueAsGuest = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            windowSizeInfo.isMedium -> {
                AuthMediumLayout(
                    state = state,
                    passwordFocusRequester = passwordFocusRequester,
                    onIntent = onIntent,
                    promptMessage = promptMessage,
                    onContinueAsGuest = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
            else -> {
                AuthCompactLayout(
                    state = state,
                    passwordFocusRequester = passwordFocusRequester,
                    onIntent = onIntent,
                    promptMessage = promptMessage,
                    onContinueAsGuest = onContinueAsGuest,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

/**
 * Адаптивний макет для широких екранів (Expanded: Desktop, Tablets landscape, Web)
 * Розбиває інтерфейс на дві колонки: брендовий промо-блок зліва та інтерактивну форму авторизації справа.
 */
@Composable
private fun AuthExpandedLayout(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String?,
    onContinueAsGuest: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier.padding(32.dp),
        horizontalArrangement = Arrangement.spacedBy(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Ліва колонка: промо-панель з брендингом та ключовими перевагами платформи
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(32.dp))
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(32.dp))
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(colors.primary.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        .border(1.5.dp, colors.primary.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = stringResource(Res.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    fontSize = 34.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    text = stringResource(Res.string.app_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    lineHeight = 26.sp
                )

                Spacer(Modifier.height(36.dp))

                AuthFeatureItem(
                    icon = Icons.Default.Search,
                    text = stringResource(Res.string.auth_feature_discover)
                )
                Spacer(Modifier.height(18.dp))
                AuthFeatureItem(
                    icon = Icons.Default.ConfirmationNumber,
                    text = stringResource(Res.string.auth_feature_tickets)
                )
                Spacer(Modifier.height(18.dp))
                AuthFeatureItem(
                    icon = Icons.Default.Event,
                    text = stringResource(Res.string.auth_feature_organize)
                )
            }
        }

        // Права колонка: форма входу/реєстрації
        Box(
            modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                AuthFormContent(
                    state = state,
                    passwordFocusRequester = passwordFocusRequester,
                    onIntent = onIntent,
                    promptMessage = promptMessage,
                    onContinueAsGuest = onContinueAsGuest
                )
            }
        }
    }
}

/**
 * Адаптивний макет для планшетів у портретній орієнтації (Medium Width)
 * Центрує акуратну картку з формою авторизації та обмежує її максимальну ширину.
 */
@Composable
private fun AuthMediumLayout(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String?,
    onContinueAsGuest: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outlineVariant, RoundedCornerShape(32.dp))
                .verticalScroll(rememberScrollState())
                .padding(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            AuthFormContent(
                state = state,
                passwordFocusRequester = passwordFocusRequester,
                onIntent = onIntent,
                promptMessage = promptMessage,
                onContinueAsGuest = onContinueAsGuest
            )
        }
    }
}

/**
 * Адаптивний макет для горизонтальної орієнтації смартфонів (Compact Height)
 * Розміщує компактну іконку та назву зліва, а форму з можливістю скролу справа.
 */
@Composable
private fun AuthCompactHeightLayout(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String?,
    onContinueAsGuest: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Компактний бренд-блок
        Column(
            modifier = Modifier
                .weight(0.7f)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
        }

        // Форма з можливістю вертикальної прокрутки
        Column(
            modifier = Modifier
                .weight(1.3f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AuthFormContent(
                state = state,
                passwordFocusRequester = passwordFocusRequester,
                onIntent = onIntent,
                promptMessage = promptMessage,
                onContinueAsGuest = onContinueAsGuest,
                compactSpacing = true
            )
        }
    }
}

/**
 * Стандартний мобільний макет (Compact Width)
 */
@Composable
private fun AuthCompactLayout(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String?,
    onContinueAsGuest: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AuthFormContent(
                state = state,
                passwordFocusRequester = passwordFocusRequester,
                onIntent = onIntent,
                promptMessage = promptMessage,
                onContinueAsGuest = onContinueAsGuest
            )
        }
    }
}

/**
 * Спільний вміст форми: перемикач вкладок, поля введення, кнопка відправки та лінк перемикання.
 */
@Composable
private fun AuthFormContent(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    promptMessage: String? = null,
    onContinueAsGuest: (() -> Unit)? = null,
    compactSpacing: Boolean = false
) {
    val isRegistering = state.isRegistering
    val colors = MaterialTheme.colorScheme

    Text(
        text = stringResource(if (isRegistering) Res.string.auth_signup_title else Res.string.auth_sign_in_title),
        style = if (compactSpacing) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = colors.onBackground
    )

    if (!promptMessage.isNullOrBlank()) {
        Spacer(Modifier.height(if (compactSpacing) 10.dp else 14.dp))
        Surface(
            color = colors.primaryContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = promptMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer
                )
            }
        }
    }

    Spacer(Modifier.height(if (compactSpacing) 12.dp else 24.dp))

    Surface(
        color = colors.surfaceContainerHigh,
        shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(4.dp)) {
            AuthTab(
                text = stringResource(Res.string.auth_tab_login),
                selected = !isRegistering,
                modifier = Modifier.weight(1f),
                onClick = { onIntent(AuthIntent.SelectLogin) }
            )
            AuthTab(
                text = stringResource(Res.string.auth_tab_register),
                selected = isRegistering,
                modifier = Modifier.weight(1f),
                onClick = { onIntent(AuthIntent.SelectRegister) }
            )
        }
    }

    Spacer(Modifier.height(if (compactSpacing) 14.dp else 24.dp))

    if (isRegistering) {
        RegisterForm(state, passwordFocusRequester, onIntent, compactSpacing)
    } else {
        LoginForm(state, passwordFocusRequester, onIntent, compactSpacing)
    }

    // Error banner
    if (state.authError != null) {
        Spacer(Modifier.height(if (compactSpacing) 6.dp else 10.dp))
        Text(
            text = state.authError,
            color = colors.error,
            style = MaterialTheme.typography.bodySmall
        )
    }

    if (state.authMessage != null) {
        Spacer(Modifier.height(if (compactSpacing) 6.dp else 10.dp))
        Text(
            text = state.authMessage,
            color = colors.secondary,
            style = MaterialTheme.typography.bodySmall
        )
    }

    Spacer(Modifier.height(if (compactSpacing) 8.dp else 16.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(if (isRegistering) Res.string.auth_switch_to_login else Res.string.auth_switch_to_register),
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        TextButton(onClick = {
            onIntent(if (isRegistering) AuthIntent.SelectLogin else AuthIntent.SelectRegister)
        }) {
            Text(
                stringResource(if (isRegistering) Res.string.auth_tab_login else Res.string.auth_tab_register),
                color = colors.secondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (onContinueAsGuest != null) {
        Spacer(Modifier.height(if (compactSpacing) 4.dp else 8.dp))
        OutlinedButton(
            onClick = onContinueAsGuest,
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compactSpacing) 44.dp else 48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.auth_continue_as_guest),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun AuthFeatureItem(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LoginForm(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    compactSpacing: Boolean = false
) {
    AuthField(
        value = state.email,
        onValueChange = { onIntent(AuthIntent.EmailChanged(it)) },
        label = stringResource(Res.string.auth_email_or_username_label),
        error = state.emailError,
        keyboardType = KeyboardType.Email,
        onNext = { passwordFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(if (compactSpacing) 8.dp else 14.dp))
    AuthField(
        value = state.password,
        onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
        label = stringResource(Res.string.auth_password_label),
        password = true,
        isPasswordVisible = state.isPasswordVisible,
        onTogglePasswordVisibility = { onIntent(AuthIntent.TogglePasswordVisibility) },
        error = state.passwordError,
        modifier = Modifier.focusRequester(passwordFocusRequester),
        onDone = { onIntent(AuthIntent.Submit) }
    )
    Spacer(Modifier.height(4.dp))
    PasswordVisibilityToggle(
        isPasswordVisible = state.isPasswordVisible,
        onToggle = { onIntent(AuthIntent.TogglePasswordVisibility) }
    )
    Spacer(Modifier.height(if (compactSpacing) 8.dp else 16.dp))
    AuthSubmitButton(
        text = stringResource(Res.string.auth_login_button),
        isLoading = state.isLoading,
        onClick = { onIntent(AuthIntent.Submit) },
        compact = compactSpacing
    )
}

@Composable
private fun RegisterForm(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    compactSpacing: Boolean = false
) {
    val emailFocusRequester = remember { FocusRequester() }
    AuthField(
        value = state.name,
        onValueChange = { onIntent(AuthIntent.NameChanged(it)) },
        label = stringResource(Res.string.auth_name_label),
        error = state.nameError,
        onNext = { emailFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(if (compactSpacing) 8.dp else 14.dp))
    AuthField(
        value = state.email,
        onValueChange = { onIntent(AuthIntent.EmailChanged(it)) },
        label = stringResource(Res.string.auth_email_label),
        error = state.emailError,
        keyboardType = KeyboardType.Email,
        modifier = Modifier.focusRequester(emailFocusRequester),
        onNext = { passwordFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(if (compactSpacing) 8.dp else 14.dp))
    AuthField(
        value = state.password,
        onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
        label = stringResource(Res.string.auth_password_label),
        password = true,
        isPasswordVisible = state.isPasswordVisible,
        onTogglePasswordVisibility = { onIntent(AuthIntent.TogglePasswordVisibility) },
        error = state.passwordError,
        helperText = stringResource(Res.string.auth_password_requirements),
        modifier = Modifier.focusRequester(passwordFocusRequester),
        onDone = { onIntent(AuthIntent.Submit) }
    )
    Spacer(Modifier.height(4.dp))
    PasswordVisibilityToggle(
        isPasswordVisible = state.isPasswordVisible,
        onToggle = { onIntent(AuthIntent.TogglePasswordVisibility) }
    )
    Spacer(Modifier.height(if (compactSpacing) 8.dp else 16.dp))
    AuthSubmitButton(
        text = stringResource(Res.string.auth_create_account),
        isLoading = state.isLoading,
        onClick = { onIntent(AuthIntent.Submit) },
        compact = compactSpacing
    )
}

@Composable
private fun PasswordVisibilityToggle(
    isPasswordVisible: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isPasswordVisible,
            onCheckedChange = { onToggle() }
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(
                if (isPasswordVisible) Res.string.auth_hide_password
                else Res.string.auth_show_password
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AuthSubmitButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 48.dp else 54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = colors.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AuthTab(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(44.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) { Text(text, fontWeight = FontWeight.SemiBold) }
    } else {
        TextButton(
            onClick = onClick,
            modifier = modifier.height(44.dp),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
        ) { Text(text) }
    }
}

@Composable
private fun AuthField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    password: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    error: AuthFieldError? = null,
    helperText: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null
) {
    val visualTransformation = when {
        password && !isPasswordVisible -> PasswordVisualTransformation()
        else -> VisualTransformation.None
    }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = visualTransformation,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        isError = error != null,
        supportingText = when {
            error != null -> ({ Text(stringResource(error.resource())) })
            helperText != null -> ({ Text(helperText) })
            else -> null
        },
        trailingIcon = if (password) {
            {
                androidx.compose.material3.IconButton(
                    onClick = { onTogglePasswordVisibility?.invoke() }
                ) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (isPasswordVisible) "Сховати пароль" else "Показати пароль",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (password) KeyboardType.Password else keyboardType,
            imeAction = if (password) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext?.invoke() },
            onDone = { onDone?.invoke() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
private fun AuthFieldError.resource() = when (this) {
    AuthFieldError.REQUIRED -> Res.string.auth_error_required
    AuthFieldError.INVALID_EMAIL -> Res.string.auth_error_email
    AuthFieldError.PASSWORD_TOO_SHORT -> Res.string.auth_error_password_length
    AuthFieldError.PASSWORD_MISSING_UPPERCASE -> Res.string.auth_error_password_uppercase
    AuthFieldError.PASSWORD_MISSING_LOWERCASE -> Res.string.auth_error_password_lowercase
    AuthFieldError.PASSWORD_MISSING_DIGIT -> Res.string.auth_error_password_digit
}
