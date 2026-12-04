package ua.education.eventplatform.domain.usecase.auth

import kotlinx.coroutines.flow.StateFlow
import ua.education.eventplatform.domain.model.UserAccessProfile
import ua.education.eventplatform.domain.repository.AuthRepository

class ObserveUserAccessUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): StateFlow<UserAccessProfile> = authRepository.observeAccessProfile()
}
