package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.repository.AuthRepositoryImpl
import ua.education.eventplatform.domain.repository.AuthRepository
import ua.education.eventplatform.domain.usecase.auth.IsUserAuthenticatedUseCase
import ua.education.eventplatform.domain.usecase.auth.LoginUseCase
import ua.education.eventplatform.domain.usecase.auth.LogoutUseCase
import ua.education.eventplatform.domain.usecase.auth.RegisterUseCase

val authModule = module {
    singleOf(::AuthRepositoryImpl) bind AuthRepository::class

    factoryOf(::LoginUseCase)
    factoryOf(::RegisterUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsUserAuthenticatedUseCase)
}
