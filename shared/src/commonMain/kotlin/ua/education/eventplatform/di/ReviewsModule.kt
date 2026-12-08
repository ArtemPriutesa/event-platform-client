package ua.education.eventplatform.di

import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ua.education.eventplatform.data.reviews.ReviewsRepositoryImpl
import ua.education.eventplatform.data.reviews.service.KtorReviewsService
import ua.education.eventplatform.data.reviews.service.ReviewsService
import ua.education.eventplatform.domain.repository.EventReviewsRepository
import ua.education.eventplatform.presentation.screen.reviews.AddReviewViewModel
import ua.education.eventplatform.presentation.screen.reviews.EventReviewsViewModel

val reviewsModule = module {
    singleOf(::KtorReviewsService) bind ReviewsService::class
    singleOf(::ReviewsRepositoryImpl) bind EventReviewsRepository::class

    viewModelOf(::EventReviewsViewModel)
    viewModelOf(::AddReviewViewModel)
}
