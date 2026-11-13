package ua.education.eventplatform.domain.repository

import ua.education.eventplatform.domain.model.Review

interface ReviewRepository {
    suspend fun getEventReviews(eventId: String): Result<List<Review>>
    suspend fun addReview(eventId: String, rating: Int, comment: String): Result<Review>
    suspend fun deleteReview(id: String): Result<Unit>
}
