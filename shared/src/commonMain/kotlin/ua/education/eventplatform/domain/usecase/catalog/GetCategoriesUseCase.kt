package ua.education.eventplatform.domain.usecase.catalog

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.repository.EventCatalogRepository

class GetCategoriesUseCase(
    private val eventCatalogRepository: EventCatalogRepository
) {
    suspend operator fun invoke(): Result<List<CatalogCategory>> {
        return eventCatalogRepository.getCategories()
    }
}
