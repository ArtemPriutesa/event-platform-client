package ua.education.eventplatform.presentation.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import eventplatform.shared.generated.resources.Res
import eventplatform.shared.generated.resources.auth_create_account
import eventplatform.shared.generated.resources.auth_error_email
import eventplatform.shared.generated.resources.auth_error_password_length
import eventplatform.shared.generated.resources.auth_error_required
import eventplatform.shared.generated.resources.auth_email_label
import eventplatform.shared.generated.resources.auth_login_button
import eventplatform.shared.generated.resources.auth_name_label
import eventplatform.shared.generated.resources.auth_password_label
import eventplatform.shared.generated.resources.auth_sign_in_title
import eventplatform.shared.generated.resources.auth_signup_title
import eventplatform.shared.generated.resources.auth_switch_to_login
import eventplatform.shared.generated.resources.auth_switch_to_register
import eventplatform.shared.generated.resources.auth_tab_login
import eventplatform.shared.generated.resources.auth_tab_register
import org.jetbrains.compose.resources.stringResource

@Composable
fun AuthScreen(
    state: AuthState,
    onIntent: (AuthIntent) -> Unit
) {
    val passwordFocusRequester = remember { FocusRequester() }
    val isRegistering = state.isRegistering

    val colors = MaterialTheme.colorScheme

    Scaffold(containerColor = colors.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(if (isRegistering) Res.string.auth_signup_title else Res.string.auth_sign_in_title),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground
            )
            Spacer(Modifier.height(28.dp))

            Surface(
                color = colors.surfaceVariant,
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

            Spacer(Modifier.height(24.dp))
            if (isRegistering) {
                RegisterForm(state, passwordFocusRequester, onIntent)
            } else {
                LoginForm(state, passwordFocusRequester, onIntent)
            }

            Spacer(Modifier.height(12.dp))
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
        }
    }
}

@Composable
private fun LoginForm(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit
) {
    AuthField(
        value = state.email,
        onValueChange = { onIntent(AuthIntent.EmailChanged(it)) },
        label = stringResource(Res.string.auth_email_label),
        error = state.emailError,
        keyboardType = KeyboardType.Email,
        onNext = { passwordFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(14.dp))
    AuthField(
        value = state.password,
        onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
        label = stringResource(Res.string.auth_password_label),
        password = true,
        error = state.passwordError,
        modifier = Modifier.focusRequester(passwordFocusRequester),
        onDone = { onIntent(AuthIntent.Submit) }
    )
    Spacer(Modifier.height(24.dp))
    AuthSubmitButton(text = stringResource(Res.string.auth_login_button), onClick = { onIntent(AuthIntent.Submit) })
}

@Composable
private fun RegisterForm(
    state: AuthState,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit
) {
    AuthField(
        value = state.name,
        onValueChange = { onIntent(AuthIntent.NameChanged(it)) },
        label = stringResource(Res.string.auth_name_label),
        error = state.nameError,
        onNext = { passwordFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(14.dp))
    AuthField(
        value = state.email,
        onValueChange = { onIntent(AuthIntent.EmailChanged(it)) },
        label = stringResource(Res.string.auth_email_label),
        error = state.emailError,
        keyboardType = KeyboardType.Email,
        onNext = { passwordFocusRequester.requestFocus() }
    )
    Spacer(Modifier.height(14.dp))
    AuthField(
        value = state.password,
        onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
        label = stringResource(Res.string.auth_password_label),
        password = true,
        error = state.passwordError,
        modifier = Modifier.focusRequester(passwordFocusRequester),
        onDone = { onIntent(AuthIntent.Submit) }
    )
    Spacer(Modifier.height(24.dp))
    AuthSubmitButton(text = stringResource(Res.string.auth_create_account), onClick = { onIntent(AuthIntent.Submit) })
}

@Composable
private fun AuthSubmitButton(text: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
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
    error: AuthFieldError? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        isError = error != null,
        supportingText = error?.let { fieldError ->
            { Text(stringResource(fieldError.resource())) }
        },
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
}
