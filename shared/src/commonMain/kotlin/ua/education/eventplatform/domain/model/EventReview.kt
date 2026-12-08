package ua.education.eventplatform.domain.model

data class EventReviewComment(
    val author: String,
    val avatarUrl: String? = null,
    val text: String,
    val createdAt: String
)

data class EventReview(
    val id: String,
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val ticketPublicId: String,
    val userPublicId: String,
    val author: String,
    val avatarUrl: String? = null,
    val authorEmail: String? = null,
    val rating: Int,
    val text: String,
    val photos: List<String> = emptyList(),
    val comments: List<EventReviewComment> = emptyList(),
    val discussionId: String? = null,
    val createdAt: String,
    val updatedAt: String,
    val version: Long
)

data class CreateReviewPayload(
    val eventPublicId: String,
    val eventTitleSnapshot: String,
    val ticketPublicId: String,
    val userPublicId: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val authorEmail: String? = null,
    val rating: Int,
    val text: String,
    val photos: List<String>? = null
)

data class UpdateReviewPayload(
    val expectedVersion: Long,
    val rating: Int,
    val text: String,
    val photos: List<String>? = null
)
