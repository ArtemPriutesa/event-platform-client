package ua.education.eventplatform.data.reviews

import ua.education.eventplatform.data.reviews.model.CreateReviewRequestDto
import ua.education.eventplatform.data.reviews.model.ReviewCommentResponseDto
import ua.education.eventplatform.data.reviews.model.ReviewResponseDto
import ua.education.eventplatform.data.reviews.model.UpdateReviewRequestDto
import ua.education.eventplatform.data.reviews.service.ReviewsService
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.map
import ua.education.eventplatform.domain.model.CreateReviewPayload
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.EventReviewComment
import ua.education.eventplatform.domain.model.UpdateReviewPayload
import ua.education.eventplatform.domain.repository.EventReviewsRepository

class ReviewsRepositoryImpl(
    private val service: ReviewsService
) : EventReviewsRepository {

    override suspend fun getReviews(
        eventPublicId: String?,
        search: String?,
        page: Int,
        pageSize: Int
    ): Result<List<EventReview>> {
        return service.getReviews(
            eventPublicId = eventPublicId,
            search = search,
            page = page,
            pageSize = pageSize
        ).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getReviewById(id: String): Result<EventReview> {
        return service.getReviewById(id).map { it.toDomain() }
    }

    override suspend fun createReview(payload: CreateReviewPayload): Result<EventReview> {
        val dto = CreateReviewRequestDto(
            eventPublicId = payload.eventPublicId.trim(),
            eventTitleSnapshot = payload.eventTitleSnapshot.trim(),
            ticketPublicId = payload.ticketPublicId.trim(),
            userPublicId = payload.userPublicId.trim(),
            displayName = payload.displayName.trim(),
            avatarUrl = payload.avatarUrl?.trim()?.takeIf { it.isNotBlank() },
            authorEmail = payload.authorEmail?.trim()?.takeIf { it.isNotBlank() },
            rating = payload.rating.coerceIn(1, 5),
            text = payload.text.trim(),
            photos = payload.photos?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
        )
        return service.createReview(dto).map { it.toDomain() }
    }

    override suspend fun updateReview(id: String, payload: UpdateReviewPayload): Result<Unit> {
        val dto = UpdateReviewRequestDto(
            expectedVersion = payload.expectedVersion,
            rating = payload.rating.coerceIn(1, 5),
            text = payload.text.trim(),
            photos = payload.photos?.filter { it.isNotBlank() }
        )
        return service.updateReview(id, dto)
    }

    override suspend fun deleteReview(id: String, expectedVersion: Long): Result<Unit> {
        return service.deleteReview(id, expectedVersion)
    }
}

internal fun ReviewCommentResponseDto.toDomain(): EventReviewComment = EventReviewComment(
    author = author,
    avatarUrl = avatarUrl,
    text = text,
    createdAt = createdAt
)

internal fun ReviewResponseDto.toDomain(): EventReview = EventReview(
    id = id,
    eventPublicId = eventPublicId,
    eventTitleSnapshot = eventTitleSnapshot,
    ticketPublicId = ticketPublicId,
    userPublicId = userPublicId,
    author = author,
    avatarUrl = avatarUrl,
    authorEmail = authorEmail,
    rating = rating,
    text = text,
    photos = photos,
    comments = comments.map { it.toDomain() },
    discussionId = discussionId,
    createdAt = createdAt,
    updatedAt = updatedAt,
    version = version
)
