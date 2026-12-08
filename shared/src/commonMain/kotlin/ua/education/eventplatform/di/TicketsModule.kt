package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.ticketing.TicketingRepositoryImpl
import ua.education.eventplatform.data.ticketing.service.KtorTicketingService
import ua.education.eventplatform.data.ticketing.service.TicketingService
import ua.education.eventplatform.domain.repository.TicketingRepository
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.GetSavedTicketByCodeUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.screen.booking.BookTicketsViewModel
import ua.education.eventplatform.presentation.screen.booking.ManageTicketTypesViewModel
import ua.education.eventplatform.presentation.screen.booking.OrderDetailsViewModel
import ua.education.eventplatform.presentation.screen.booking.TicketDetailsViewModel
import ua.education.eventplatform.presentation.screen.booking.TicketScannerViewModel
import ua.education.eventplatform.presentation.screen.main.TicketsViewModel

val ticketsModule = module {
    singleOf(::KtorTicketingService) bind TicketingService::class
    singleOf(::TicketingRepositoryImpl) bind TicketingRepository::class

    factoryOf(::ObserveSavedTicketsUseCase)
    factoryOf(::ObserveSavedEventIdsUseCase)
    factoryOf(::ToggleSavedTicketUseCase)
    factoryOf(::DeleteSavedTicketUseCase)
    factoryOf(::GetSavedTicketByCodeUseCase)

    viewModelOf(::TicketsViewModel)
    viewModelOf(::BookTicketsViewModel)
    viewModelOf(::OrderDetailsViewModel)
    viewModelOf(::ManageTicketTypesViewModel)
    viewModelOf(::TicketScannerViewModel)
    viewModelOf(::TicketDetailsViewModel)
}
