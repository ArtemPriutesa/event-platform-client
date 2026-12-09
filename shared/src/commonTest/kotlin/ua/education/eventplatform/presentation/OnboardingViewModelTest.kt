package ua.education.eventplatform.presentation

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.education.eventplatform.domain.usecase.CompleteOnboardingUseCase
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingEffect
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingIntent
import ua.education.eventplatform.presentation.screen.onboarding.OnboardingViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class OnboardingViewModelTest {

    @Test
    fun nextAndPreviousPageRespectBounds() {
        val repository = FakeOnboardingRepository()
        val viewModel = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        assertEquals(0, viewModel.state.value.currentPage)
        assertFalse(viewModel.state.value.isCompleted)

        viewModel.onIntent(OnboardingIntent.PreviousPage)
        assertEquals(0, viewModel.state.value.currentPage)

        viewModel.onIntent(OnboardingIntent.NextPage)
        assertEquals(1, viewModel.state.value.currentPage)

        viewModel.onIntent(OnboardingIntent.NextPage)
        assertEquals(2, viewModel.state.value.currentPage)

        viewModel.onIntent(OnboardingIntent.PreviousPage)
        assertEquals(1, viewModel.state.value.currentPage)
    }

    @Test
    fun pageChangedClampsOutOfRangeValues() {
        val repository = FakeOnboardingRepository()
        val viewModel = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        viewModel.onIntent(OnboardingIntent.PageChanged(-5))
        assertEquals(0, viewModel.state.value.currentPage)

        viewModel.onIntent(OnboardingIntent.PageChanged(99))
        assertEquals(viewModel.state.value.totalPages - 1, viewModel.state.value.currentPage)
    }

    @Test
    fun nextPageOnLastPageCompletesOnboardingAndEmitsNavigationEffect() = runTest {
        val repository = FakeOnboardingRepository()
        val viewModel = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        val lastPageIndex = viewModel.state.value.totalPages - 1
        viewModel.onIntent(OnboardingIntent.PageChanged(lastPageIndex))
        viewModel.onIntent(OnboardingIntent.NextPage)

        assertTrue(viewModel.state.value.isCompleted)
        assertTrue(repository.completed)
        assertEquals(1, repository.setCompletedCalls)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effects.first())
    }

    @Test
    fun skipOnboardingIsIdempotent() = runTest {
        val repository = FakeOnboardingRepository()
        val viewModel = OnboardingViewModel(CompleteOnboardingUseCase(repository))

        viewModel.onIntent(OnboardingIntent.SkipOnboarding)
        viewModel.onIntent(OnboardingIntent.CompleteOnboarding)

        assertTrue(viewModel.state.value.isCompleted)
        assertEquals(1, repository.setCompletedCalls)
        assertEquals(OnboardingEffect.NavigateToAuth, viewModel.effects.first())
    }
}
