package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.local.security.KSafeKeyStorage
import ua.education.eventplatform.data.local.security.SecureKeyStorage
import ua.education.eventplatform.data.repository.KSafeSecureKeyRepository
import ua.education.eventplatform.domain.repository.SecureKeyRepository
import ua.education.eventplatform.domain.usecase.security.ClearAuthTokensUseCase
import ua.education.eventplatform.domain.usecase.security.GetAuthTokensUseCase
import ua.education.eventplatform.domain.usecase.security.GetSecureKeyUseCase
import ua.education.eventplatform.domain.usecase.security.RemoveSecureKeyUseCase
import ua.education.eventplatform.domain.usecase.security.SaveAuthTokensUseCase
import ua.education.eventplatform.domain.usecase.security.SaveSecureKeyUseCase

val securityModule = module {
    singleOf(::KSafeKeyStorage) bind SecureKeyStorage::class
    singleOf(::KSafeSecureKeyRepository) bind SecureKeyRepository::class

    factoryOf(::SaveSecureKeyUseCase)
    factoryOf(::GetSecureKeyUseCase)
    factoryOf(::RemoveSecureKeyUseCase)
    factoryOf(::SaveAuthTokensUseCase)
    factoryOf(::GetAuthTokensUseCase)
    factoryOf(::ClearAuthTokensUseCase)
}
