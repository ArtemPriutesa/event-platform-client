package ua.education.eventplatform.domain.usecase.catalog

import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.repository.EventCatalogRepository

class GetEventsPageUseCase(
    private val eventCatalogRepository: EventCatalogRepository
) {
    suspend operator fun invoke(
        page: Int,
        pageSize: Int,
        categoryId: Long? = null,
        search: String? = null,
        status: String? = null
    ): Result<EventsPage> {
        return eventCatalogRepository.getEventsPage(
            page = page,
            pageSize = pageSize,
            categoryId = categoryId,
            search = search,
            status = status
        )
    }
}
