package ua.education.eventplatform.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.catalog.EventCatalogRepositoryImpl
import ua.education.eventplatform.data.catalog.service.EventCatalogService
import ua.education.eventplatform.data.catalog.service.KtorEventCatalogService
import ua.education.eventplatform.domain.repository.EventCatalogRepository
import ua.education.eventplatform.domain.usecase.catalog.GetCategoriesUseCase
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase
import ua.education.eventplatform.presentation.screen.catalog.CreateEditEventViewModel
import ua.education.eventplatform.presentation.screen.catalog.EventDetailsViewModel
import ua.education.eventplatform.presentation.screen.main.HomeViewModel
import ua.education.eventplatform.presentation.screen.main.SearchViewModel

val catalogModule = module {
    singleOf(::KtorEventCatalogService) bind EventCatalogService::class
    singleOf(::EventCatalogRepositoryImpl) bind EventCatalogRepository::class

    factoryOf(::GetEventsPageUseCase)
    factoryOf(::GetCategoriesUseCase)

    viewModelOf(::HomeViewModel)
    viewModelOf(::SearchViewModel)
    viewModelOf(::EventDetailsViewModel)
    viewModelOf(::CreateEditEventViewModel)
}
