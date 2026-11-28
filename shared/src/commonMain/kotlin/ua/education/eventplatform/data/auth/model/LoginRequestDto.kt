package ua.education.eventplatform.data.auth.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val emailOrUserName: String,
    val password: String
)
