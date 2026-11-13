package ua.education.eventplatform.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Review(
    val id: String,
    val eventId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAt: String
)
