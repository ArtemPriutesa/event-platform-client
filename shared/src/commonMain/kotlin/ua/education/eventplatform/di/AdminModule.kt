package ua.education.eventplatform.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.payments.PaymentsRepositoryImpl
import ua.education.eventplatform.data.payments.service.PaymentsService
import ua.education.eventplatform.data.payments.service.PaymentsServiceImpl
import ua.education.eventplatform.data.users.KtorUsersService
import ua.education.eventplatform.data.users.UsersRepositoryImpl
import ua.education.eventplatform.data.users.UsersService
import ua.education.eventplatform.domain.repository.PaymentsRepository
import ua.education.eventplatform.domain.repository.UsersRepository
import ua.education.eventplatform.presentation.screen.management.PaymentsViewModel
import ua.education.eventplatform.presentation.screen.management.UsersManagementViewModel

val adminModule = module {
    singleOf(::PaymentsServiceImpl) bind PaymentsService::class
    singleOf(::PaymentsRepositoryImpl) bind PaymentsRepository::class
    singleOf(::KtorUsersService) bind UsersService::class
    singleOf(::UsersRepositoryImpl) bind UsersRepository::class

    viewModelOf(::PaymentsViewModel)
    viewModelOf(::UsersManagementViewModel)
}
