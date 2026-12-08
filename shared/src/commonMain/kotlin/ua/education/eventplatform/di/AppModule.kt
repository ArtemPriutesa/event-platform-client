package ua.education.eventplatform.di

import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.repository.SettingsOnboardingRepository
import ua.education.eventplatform.domain.repository.OnboardingRepository
import ua.education.eventplatform.domain.usecase.CompleteOnboardingUseCase
import ua.education.eventplatform.domain.usecase.IsOnboardingCompletedUseCase
import ua.education.eventplatform.presentation.screen.auth.AuthViewModel
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingViewModel

val onboardingModule = module {
    singleOf(::SettingsOnboardingRepository) bind OnboardingRepository::class
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
    factoryOf(::IsOnboardingCompletedUseCase)
    factoryOf(::CompleteOnboardingUseCase)
}

val appModule = module {
    includes(
        platformModule,
        securityModule,
        networkModule,
        authModule,
        catalogModule,
        ticketsModule,
        reviewsModule,
        adminModule,
        onboardingModule
    )
    single<Settings> { Settings() }
}
