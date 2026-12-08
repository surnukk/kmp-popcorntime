package ua.morozova.popcorntime

import ua.morozova.popcorntime.domain.usecase.IsOnboardingCompletedUseCase
import ua.morozova.popcorntime.domain.usecase.auth.IsAuthorizedUseCase
import ua.morozova.popcorntime.fakes.FakeAuthRepository
import ua.morozova.popcorntime.fakes.FakeOnboardingRepository
import ua.morozova.popcorntime.navigation.Screen
import kotlin.test.Test
import kotlin.test.assertEquals

class MainViewModelTest {

    private fun viewModel(loggedIn: Boolean, onboardingDone: Boolean): MainViewModel {
        val auth = FakeAuthRepository().apply { setLoggedIn(loggedIn) }
        val onboarding = FakeOnboardingRepository(onboardingDone)
        return MainViewModel(IsOnboardingCompletedUseCase(onboarding), IsAuthorizedUseCase(auth))
    }

    @Test
    fun loggedInUser_startsOnHome() {
        assertEquals(Screen.Home, viewModel(loggedIn = true, onboardingDone = true).startScreen)
    }

    @Test
    fun loggedInUser_startsOnHome_evenIfOnboardingNotDone() {
        assertEquals(Screen.Home, viewModel(loggedIn = true, onboardingDone = false).startScreen)
    }

    @Test
    fun loggedOutUser_afterOnboarding_startsOnAuth() {
        assertEquals(Screen.Auth, viewModel(loggedIn = false, onboardingDone = true).startScreen)
    }

    @Test
    fun newUser_startsOnOnboarding() {
        assertEquals(Screen.Onboarding, viewModel(loggedIn = false, onboardingDone = false).startScreen)
    }
}