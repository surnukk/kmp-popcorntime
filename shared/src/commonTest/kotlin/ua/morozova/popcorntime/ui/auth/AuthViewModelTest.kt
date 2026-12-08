package ua.morozova.popcorntime.ui.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.morozova.popcorntime.domain.ValidationError
import ua.morozova.popcorntime.domain.auth.AuthError
import ua.morozova.popcorntime.domain.auth.AuthException
import ua.morozova.popcorntime.domain.usecase.auth.LoginUseCase
import ua.morozova.popcorntime.domain.usecase.validation.ValidateUsernameUseCase
import ua.morozova.popcorntime.fakes.FakeAuthRepository
import ua.morozova.popcorntime.ui.auth.AuthContract.Effect
import ua.morozova.popcorntime.ui.auth.AuthContract.Intent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private lateinit var repository: FakeAuthRepository

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeAuthRepository()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = AuthViewModel(ValidateUsernameUseCase(), LoginUseCase(repository))

    private fun AuthViewModel.fill(username: String = "emilys", password: String = "emilyspass") {
        onIntent(Intent.UsernameChanged(username))
        onIntent(Intent.PasswordChanged(password))
    }

    @Test
    fun initialState_isEmpty() {
        val state = viewModel().state.value
        assertEquals("", state.username)
        assertEquals("", state.password)
        assertFalse(state.isPasswordVisible)
        assertFalse(state.isLoading)
        assertNull(state.usernameError)
    }

    @Test
    fun typing_updatesStateAndClearsError() {
        val vm = viewModel()
        vm.onIntent(Intent.SignInClicked) // порожні поля -> помилки
        assertEquals(ValidationError.UsernameEmpty, vm.state.value.usernameError)

        vm.onIntent(Intent.UsernameChanged("emilys"))

        assertEquals("emilys", vm.state.value.username)
        assertNull(vm.state.value.usernameError)
        // помилка пароля лишається, поки його не змінили
        assertEquals(ValidationError.PasswordEmpty, vm.state.value.passwordError)
    }

    @Test
    fun togglePasswordVisibility_flipsFlag() {
        val vm = viewModel()
        vm.onIntent(Intent.TogglePasswordVisibility)
        assertTrue(vm.state.value.isPasswordVisible)
        vm.onIntent(Intent.TogglePasswordVisibility)
        assertFalse(vm.state.value.isPasswordVisible)
    }

    @Test
    fun signIn_emptyFields_showsErrorsAndDoesNotCallLogin() {
        val vm = viewModel()
        vm.onIntent(Intent.SignInClicked)

        assertEquals(ValidationError.UsernameEmpty, vm.state.value.usernameError)
        assertEquals(ValidationError.PasswordEmpty, vm.state.value.passwordError)
        assertEquals(0, repository.loginCalls)
    }

    @Test
    fun signIn_invalidUsername_showsErrorAndDoesNotCallLogin() {
        val vm = viewModel()
        vm.fill(username = "bad name!")
        vm.onIntent(Intent.SignInClicked)

        assertEquals(ValidationError.UsernameInvalidChars, vm.state.value.usernameError)
        assertEquals(0, repository.loginCalls)
    }

    @Test
    fun signIn_success_sendsNavigateToHome() = runTest {
        val vm = viewModel()
        vm.fill()
        vm.onIntent(Intent.SignInClicked)

        assertEquals(Effect.NavigateToHome, vm.effect.first())
        assertEquals(1, repository.loginCalls)
        assertEquals("emilys", repository.lastUsername)
        assertEquals("emilyspass", repository.lastPassword)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun signIn_authException_sendsThatError() = runTest {
        repository.loginResult = Result.failure(AuthException(AuthError.InvalidCredentials))
        val vm = viewModel()
        vm.fill()
        vm.onIntent(Intent.SignInClicked)

        assertEquals(Effect.ShowError(AuthError.InvalidCredentials), vm.effect.first())
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun signIn_unknownException_sendsUnknownError() = runTest {
        repository.loginResult = Result.failure(RuntimeException("boom"))
        val vm = viewModel()
        vm.fill()
        vm.onIntent(Intent.SignInClicked)

        assertEquals(Effect.ShowError(AuthError.Unknown), vm.effect.first())
    }

    @Test
    fun signUpClicked_sendsNavigateToRegister() = runTest {
        val vm = viewModel()
        vm.onIntent(Intent.SignUpClicked)
        assertEquals(Effect.NavigateToRegister, vm.effect.first())
    }

    @Test
    fun backClicked_sendsNavigateBack() = runTest {
        val vm = viewModel()
        vm.onIntent(Intent.BackClicked)
        assertEquals(Effect.NavigateBack, vm.effect.first())
    }
}

class LoginUseCaseTest {
    @Test
    fun login_trimsUsernameButNotPassword() = kotlinx.coroutines.test.runTest {
        val repository = FakeAuthRepository()
        LoginUseCase(repository)("  emilys  ", " pass ")

        assertEquals("emilys", repository.lastUsername)
        assertEquals(" pass ", repository.lastPassword)
    }
}