package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.auth.AuthRepositoryImpl
import ua.education.eventplatform.data.auth.UserSessionManager
import ua.education.eventplatform.data.auth.service.AuthService
import ua.education.eventplatform.data.auth.service.KtorAuthService
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.usecase.auth.IsUserAuthenticatedUseCase
import ua.education.eventplatform.domain.usecase.auth.LoginUseCase
import ua.education.eventplatform.domain.usecase.auth.LogoutUseCase
import ua.education.eventplatform.domain.usecase.auth.ObserveUserAccessUseCase
import ua.education.eventplatform.domain.usecase.auth.RegisterUseCase

val authModule = module {
    singleOf(::UserSessionManager)
    singleOf(::KtorAuthService) bind AuthService::class
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class

    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsUserAuthenticatedUseCase)
    factoryOf(::ObserveUserAccessUseCase)
}
