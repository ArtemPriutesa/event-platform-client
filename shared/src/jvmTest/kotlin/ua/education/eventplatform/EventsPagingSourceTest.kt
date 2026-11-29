package ua.education.eventplatform

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import kotlinx.coroutines.runBlocking
import ua.education.eventplatform.data.utils.Result
import ua.education.eventplatform.domain.model.CatalogCategory
import ua.education.eventplatform.domain.model.CatalogEvent
import ua.education.eventplatform.domain.model.EventsPage
import ua.education.eventplatform.domain.repository.EventCatalogRepository
import ua.education.eventplatform.domain.usecase.catalog.GetEventsPageUseCase
import ua.education.eventplatform.presentation.screen.main.EventsPagingSource
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class EventsPagingSourceTest {

    private fun sampleEvent(id: Long) = CatalogEvent(
        id = id,
        publicId = "pub-$id",
        organizerId = 1L,
        organizerName = "Organizer",
        categoryId = 1L,
        categoryName = "Concerts",
        title = "Event $id",
        description = "Description $id",
        startsAt = "2099-06-15T18:00:00+03:00",
        endsAt = "2099-06-15T21:00:00+03:00",
        status = "PUBLISHED",
        venue = null,
        tags = emptyList()
    )

    private fun fakeRepository(
        handler: (page: Int, pageSize: Int) -> Result<EventsPage>
    ): EventCatalogRepository = object : EventCatalogRepository {
        override suspend fun getEventsPage(
            page: Int,
            pageSize: Int,
            categoryId: Long?,
            search: String?,
            status: String?
        ): Result<EventsPage> = handler(page, pageSize)

        override suspend fun getEventById(id: Long): Result<CatalogEvent> =
            Result.Failure("Not implemented")

        override suspend fun getCategories(): Result<List<CatalogCategory>> =
            Result.Success(emptyList())
    }

    @Test
    fun loadFirstPageWithMoreReturnsNextKey2() = runBlocking {
        val repo = fakeRepository { page, pageSize ->
            assertEquals(1, page)
            Result.Success(
                EventsPage(
                    items = listOf(sampleEvent(1), sampleEvent(2)),
                    page = page,
                    pageSize = pageSize,
                    totalCount = 4,
                    hasMore = true
                )
            )
        }
        val pagingSource = EventsPagingSource(GetEventsPageUseCase(repo))
        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 2,
                placeholdersEnabled = false
            )
        )

        val page = assertIs<PagingSource.LoadResult.Page<Int, CatalogEvent>>(result)
        assertEquals(2, page.data.size)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun loadLastPageReturnsNullNextKey() = runBlocking {
        val repo = fakeRepository { page, pageSize ->
            assertEquals(2, page)
            Result.Success(
                EventsPage(
                    items = listOf(sampleEvent(3)),
                    page = page,
                    pageSize = pageSize,
                    totalCount = 3,
                    hasMore = false
                )
            )
        }
        val pagingSource = EventsPagingSource(GetEventsPageUseCase(repo))
        val result = pagingSource.load(
            PagingSource.LoadParams.Append(
                key = 2,
                loadSize = 2,
                placeholdersEnabled = false
            )
        )

        val page = assertIs<PagingSource.LoadResult.Page<Int, CatalogEvent>>(result)
        assertEquals(1, page.data.size)
        assertEquals(1, page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun loadFailureReturnsLoadResultError() = runBlocking {
        val repo = fakeRepository { _, _ -> Result.Failure("Network error") }
        val pagingSource = EventsPagingSource(GetEventsPageUseCase(repo))
        val result = pagingSource.load(
            PagingSource.LoadParams.Refresh(
                key = null,
                loadSize = 10,
                placeholdersEnabled = false
            )
        )

        val error = assertIs<PagingSource.LoadResult.Error<Int, CatalogEvent>>(result)
        assertEquals("Network error", error.throwable.message)
    }

    @Test
    fun getRefreshKeyReturnsNull() {
        val repo = fakeRepository { _, _ -> Result.Failure("unused") }
        val pagingSource = EventsPagingSource(GetEventsPageUseCase(repo))
        val state = PagingState<Int, CatalogEvent>(
            pages = emptyList(),
            anchorPosition = null,
            config = PagingConfig(pageSize = 10),
            leadingPlaceholderCount = 0
        )
        assertNull(pagingSource.getRefreshKey(state))
    }
}
