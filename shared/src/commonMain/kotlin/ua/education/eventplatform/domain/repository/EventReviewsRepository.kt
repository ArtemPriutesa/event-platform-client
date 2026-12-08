package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CreateReviewPayload
import ua.education.eventplatform.domain.model.EventReview
import ua.education.eventplatform.domain.model.UpdateReviewPayload

interface EventReviewsRepository {
    suspend fun getReviews(
        eventPublicId: String? = null,
        search: String? = null,
        page: Int = 1,
        pageSize: Int = 50
    ): Result<List<EventReview>>

    suspend fun getReviewById(id: String): Result<EventReview>

    suspend fun createReview(payload: CreateReviewPayload): Result<EventReview>

    suspend fun updateReview(id: String, payload: UpdateReviewPayload): Result<Unit>

    suspend fun deleteReview(id: String, expectedVersion: Long): Result<Unit>
}
