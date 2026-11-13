package ua.education.eventplatform.data.mapper

import ua.education.eventplatform.data.remote.model.AuthResponseDto
import ua.education.eventplatform.data.remote.model.UserDto
import ua.education.eventplatform.domain.model.AuthSession
import ua.education.eventplatform.domain.model.AuthTokens
import ua.education.eventplatform.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        name = name,
        email = email
    )
}

fun AuthResponseDto.toDomain(): AuthSession {
    return AuthSession(
        user = user.toDomain(),
        tokens = AuthTokens(
            accessToken = accessToken,
            refreshToken = refreshToken
        )
    )
}
