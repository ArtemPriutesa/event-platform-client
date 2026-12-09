package ua.education.eventplatform.data

import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.data.utils.toDomain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuthMapperTest {

    @Test
    fun authResponseDtoWithRefreshTokenMapsToAuthSession() {
        val dto = AuthResponseDto(
            accessToken = "eyJhbGciOiJIUzI1NiJ9.payload.sig",
            expiresIn = 3600L,
            expiresAt = "2026-12-20T15:00:00Z",
            refreshToken = "refresh-token-xyz",
            tokenType = "Bearer"
        )

        val session = dto.toDomain()

        assertEquals("eyJhbGciOiJIUzI1NiJ9.payload.sig", session.tokens.accessToken)
        assertEquals("refresh-token-xyz", session.tokens.refreshToken)
    }

    @Test
    fun authResponseDtoWithoutRefreshTokenPreservesNullRefreshToken() {
        val dto = AuthResponseDto(
            accessToken = "access-only-token",
            refreshToken = null
        )

        val session = dto.toDomain()

        assertEquals("access-only-token", session.tokens.accessToken)
        assertNull(session.tokens.refreshToken)
    }
}
