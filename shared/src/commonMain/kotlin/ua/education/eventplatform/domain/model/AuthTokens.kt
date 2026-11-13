package ua.education.eventplatform.domain.model

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String? = null
)
