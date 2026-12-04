package ua.education.eventplatform.data.utils

import ua.education.eventplatform.data.auth.model.AuthResponseDto
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens

fun AuthResponseDto.toDomain(): AuthSession {
    return AuthSession(
        tokens = AuthTokens(
            accessToken = accessToken,
            refreshToken = refreshToken
        )
    )
}
