package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ua.education.eventplatform.domain.usecase.tickets.DeleteSavedTicketUseCase
import ua.education.eventplatform.domain.usecase.tickets.GetSavedTicketByCodeUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedEventIdsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ObserveSavedTicketsUseCase
import ua.education.eventplatform.domain.usecase.tickets.ToggleSavedTicketUseCase
import ua.education.eventplatform.presentation.screen.main.TicketsViewModel

val ticketsModule = module {
    factoryOf(::ObserveSavedTicketsUseCase)
    factoryOf(::ObserveSavedEventIdsUseCase)
    factoryOf(::ToggleSavedTicketUseCase)
    factoryOf(::DeleteSavedTicketUseCase)
    factoryOf(::GetSavedTicketByCodeUseCase)

    viewModelOf(::TicketsViewModel)
}
