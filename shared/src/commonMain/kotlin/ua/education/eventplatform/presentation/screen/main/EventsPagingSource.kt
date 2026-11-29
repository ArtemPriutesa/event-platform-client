package ua.education.eventplatform.presentation.screen.main

import androidx.paging.PagingSource
import androidx.paging.PagingState
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase

class EventsPagingSource(
    private val getEventsPageUseCase: GetEventsPageUseCase,
    private val categoryId: Long? = null
) : PagingSource<Int, CatalogEvent>() {

    override fun getRefreshKey(state: PagingState<Int, CatalogEvent>): Int? = null

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, CatalogEvent> {
        val currentPage = params.key ?: STARTING_PAGE
        val pageSize = params.loadSize

        return when (
            val result = getEventsPageUseCase(
                page = currentPage,
                pageSize = pageSize,
                categoryId = categoryId
            )
        ) {
            is Result.Success -> {
                val pageData = result.data
                LoadResult.Page(
                    data = pageData.items,
                    prevKey = if (currentPage == STARTING_PAGE) null else currentPage - 1,
                    nextKey = if (pageData.hasMore) currentPage + 1 else null
                )
            }
            is Result.Failure -> {
                LoadResult.Error(Exception(result.errorMessage))
            }
        }
    }

    companion object {
        private const val STARTING_PAGE = 1
    }
}
