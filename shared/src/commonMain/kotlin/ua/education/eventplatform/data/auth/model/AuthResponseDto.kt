package ua.education.eventplatform.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val expiresAt: String,
    val tokenType: String = "Bearer"
)
