package ua.education.eventplatform.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponseDto(
    val id: String,
    val userName: String,
    val email: String,
    val message: String
)
