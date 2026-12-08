package ua.education.eventplatform.data.reviews.service

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import ua.education.eventplatform.data.reviews.model.CreateReviewRequestDto
import ua.education.eventplatform.data.reviews.model.ReviewResponseDto
import ua.education.eventplatform.data.reviews.model.UpdateReviewRequestDto
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.data.utils.safeRequest

interface ReviewsService {
    suspend fun getReviews(
        eventPublicId: String? = null,
        search: String? = null,
        page: Int = 1,
        pageSize: Int = 50
    ): Result<List<ReviewResponseDto>>

    suspend fun getReviewById(id: String): Result<ReviewResponseDto>

    suspend fun createReview(request: CreateReviewRequestDto): Result<ReviewResponseDto>

    suspend fun updateReview(id: String, request: UpdateReviewRequestDto): Result<Unit>

    suspend fun deleteReview(id: String, expectedVersion: Long): Result<Unit>
}

class KtorReviewsService(
    private val httpClient: HttpClient
) : ReviewsService {

    override suspend fun getReviews(
        eventPublicId: String?,
        search: String?,
        page: Int,
        pageSize: Int
    ): Result<List<ReviewResponseDto>> {
        return httpClient.safeRequest {
            get("api/reviews") {
                if (!eventPublicId.isNullOrBlank()) parameter("eventPublicId", eventPublicId)
                if (!search.isNullOrBlank()) parameter("search", search)
                parameter("page", page.coerceAtLeast(1))
                parameter("pageSize", pageSize.coerceIn(1, 100))
            }
        }
    }

    override suspend fun getReviewById(id: String): Result<ReviewResponseDto> {
        return httpClient.safeRequest {
            get("api/reviews/$id")
        }
    }

    override suspend fun createReview(request: CreateReviewRequestDto): Result<ReviewResponseDto> {
        return httpClient.safeRequest {
            post("api/reviews") {
                setBody(request)
            }
        }
    }

    override suspend fun updateReview(id: String, request: UpdateReviewRequestDto): Result<Unit> {
        return httpClient.safeRequest {
            put("api/reviews/$id") {
                setBody(request)
            }
        }
    }

    override suspend fun deleteReview(id: String, expectedVersion: Long): Result<Unit> {
        return httpClient.safeRequest {
            delete("api/reviews/$id") {
                parameter("expectedVersion", expectedVersion)
            }
        }
    }
}
