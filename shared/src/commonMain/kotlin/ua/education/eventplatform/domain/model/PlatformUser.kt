package ua.education.eventplatform.domain.model

data class PlatformUser(
    val id: String,
    val userName: String,
    val email: String,
    val emailConfirmed: Boolean,
    val phoneNumber: String?,
    val createdAt: String,
    val roles: List<String>
)
