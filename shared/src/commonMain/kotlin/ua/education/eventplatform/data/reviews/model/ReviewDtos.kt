package ua.education.eventplatform.data.reviews.model

import kotlinx.serialization.Serializable

@Serializable
data class ReviewCommentResponseDto(
    val author: String = "",
    val avatarUrl: String? = null,
    val text: String = "",
    val createdAt: String = ""
)

@Serializable
data class ReviewResponseDto(
    val id: String,
    val eventPublicId: String,
    val eventTitleSnapshot: String = "",
    val ticketPublicId: String = "",
    val userPublicId: String = "",
    val author: String = "",
    val avatarUrl: String? = null,
    val authorEmail: String? = null,
    val rating: Int,
    val text: String = "",
    val photos: List<String> = emptyList(),
    val comments: List<ReviewCommentResponseDto> = emptyList(),
    val discussionId: String? = null,
    val createdAt: String = "",
    val updatedAt: String = "",
    val version: Long = 1L
)

@Serializable
data class CreateReviewRequestDto(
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

@Serializable
data class UpdateReviewRequestDto(
    val expectedVersion: Long,
    val rating: Int,
    val text: String,
    val photos: List<String>? = null
)
