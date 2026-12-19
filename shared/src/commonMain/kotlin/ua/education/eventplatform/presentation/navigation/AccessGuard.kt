package ua.education.eventplatform.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ua.education.eventplatform.domain.model.UserAccessProfile

@Composable
fun RequireAccess(
    isAllowed: Boolean,
    requiredDescription: String,
    accessProfile: UserAccessProfile,
    onBackClick: () -> Unit,
    onSignInClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (isAllowed) {
        content()
    } else {
        AccessDeniedScreen(
            isAuthenticated = accessProfile.isAuthenticated,
            requiredDescription = requiredDescription,
            currentRoleLabel = accessProfile.primaryRoleLabel,
            onBackClick = onBackClick,
            onSignInClick = onSignInClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessDeniedScreen(
    isAuthenticated: Boolean = true,
    requiredDescription: String,
    currentRoleLabel: String,
    onBackClick: () -> Unit,
    onSignInClick: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isAuthenticated) "Доступ обмежено" else "Потрібна авторизація",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = if (isAuthenticated) {
                    "Ця сторінка недоступна."
                } else {
                    "Увійдіть в акаунт, щоб продовжити"
                },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Ваша поточна роль: $currentRoleLabel",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isAuthenticated) {
                    "Необхідний доступ: $requiredDescription"
                } else {
                    requiredDescription
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (!isAuthenticated && onSignInClick != null) {
                Button(
                    onClick = onSignInClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
                ) {
                    Text("Увійти / Зареєструватися", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Повернутися", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)
                ) {
                    Text("Повернутися", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
