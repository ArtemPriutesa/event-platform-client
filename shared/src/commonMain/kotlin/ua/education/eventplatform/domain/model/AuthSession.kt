package ua.education.eventplatform.domain.model

data class AuthSession(
    val user: User,
    val tokens: AuthTokens
)
