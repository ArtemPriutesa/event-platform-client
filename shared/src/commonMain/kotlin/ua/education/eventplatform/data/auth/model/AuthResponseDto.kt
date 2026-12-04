package ua.education.eventplatform.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val expiresIn: Long? = null,
    val expiresAt: String? = null,
    val refreshToken: String? = null,
    val tokenType: String = "Bearer"
)
