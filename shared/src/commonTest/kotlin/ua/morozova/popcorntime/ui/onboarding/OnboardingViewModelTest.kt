package ua.morozova.popcorntime.ui.onboarding

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.morozova.popcorntime.domain.usecase.SetOnboardingCompletedUseCase
import ua.morozova.popcorntime.fakes.FakeOnboardingRepository
import ua.morozova.popcorntime.ui.onboarding.OnboardingContract.Effect
import ua.morozova.popcorntime.ui.onboarding.OnboardingContract.Intent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private lateinit var repository: FakeOnboardingRepository

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeOnboardingRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = OnboardingViewModel(SetOnboardingCompletedUseCase(repository))

    @Test
    fun startsOnFirstPage() {
        val state = viewModel().state.value
        assertEquals(0, state.currentPage)
        assertTrue(state.isFirstPage)
        assertFalse(state.isLastPage)
    }

    @Test
    fun next_movesToNextPage() {
        val vm = viewModel()
        vm.onIntent(Intent.NextClicked)
        assertEquals(1, vm.state.value.currentPage)
    }

    @Test
    fun next_onLastPage_completesOnboardingAndNavigates() = runTest {
        val vm = viewModel()
        repeat(OnboardingContract.PAGE_COUNT - 1) { vm.onIntent(Intent.NextClicked) }
        assertTrue(vm.state.value.isLastPage)
        assertFalse(repository.completed)

        vm.onIntent(Intent.NextClicked)

        assertTrue(repository.completed)
        assertEquals(Effect.NavigateToAuth, vm.effect.first())
    }

    @Test
    fun back_onFirstPage_staysOnFirstPage() {
        val vm = viewModel()
        vm.onIntent(Intent.BackClicked)
        assertEquals(0, vm.state.value.currentPage)
    }

    @Test
    fun back_movesToPreviousPage() {
        val vm = viewModel()
        vm.onIntent(Intent.NextClicked)
        vm.onIntent(Intent.BackClicked)
        assertEquals(0, vm.state.value.currentPage)
    }

    @Test
    fun pageSelected_isCoercedToValidRange() {
        val vm = viewModel()
        vm.onIntent(Intent.PageSelected(10))
        assertEquals(OnboardingContract.PAGE_COUNT - 1, vm.state.value.currentPage)
        vm.onIntent(Intent.PageChanged(-5))
        assertEquals(0, vm.state.value.currentPage)
    }

    @Test
    fun skip_completesOnboardingAndNavigates() = runTest {
        val vm = viewModel()
        vm.onIntent(Intent.SkipClicked)

        assertTrue(repository.completed)
        assertEquals(Effect.NavigateToAuth, vm.effect.first())
    }
}