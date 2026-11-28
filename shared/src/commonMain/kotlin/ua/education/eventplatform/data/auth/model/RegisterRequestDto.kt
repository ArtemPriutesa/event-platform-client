package ua.education.eventplatform.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequestDto(
    val userName: String,
    val email: String,
    val password: String
)
