package ua.morozova.popcorntime.ui.register

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import ua.morozova.popcorntime.domain.ValidationError
import ua.morozova.popcorntime.domain.usecase.validation.ValidateConfirmPasswordUseCase
import ua.morozova.popcorntime.domain.usecase.validation.ValidateEmailUseCase
import ua.morozova.popcorntime.domain.usecase.validation.ValidatePasswordUseCase
import ua.morozova.popcorntime.domain.usecase.validation.ValidateUsernameUseCase
import ua.morozova.popcorntime.ui.register.RegisterContract.Effect
import ua.morozova.popcorntime.ui.register.RegisterContract.Intent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = RegisterViewModel(
        ValidateUsernameUseCase(),
        ValidateEmailUseCase(),
        ValidatePasswordUseCase(),
        ValidateConfirmPasswordUseCase()
    )

    private fun RegisterViewModel.fill(
        username: String = "emily_j",
        email: String = "emily@example.com",
        password: String = "abc123",
        confirm: String = "abc123"
    ) {
        onIntent(Intent.UsernameChanged(username))
        onIntent(Intent.EmailChanged(email))
        onIntent(Intent.PasswordChanged(password))
        onIntent(Intent.ConfirmPasswordChanged(confirm))
    }

    @Test
    fun register_emptyFields_setsAllErrors() {
        val vm = viewModel()
        vm.onIntent(Intent.RegisterClicked)

        val state = vm.state.value
        assertEquals(ValidationError.UsernameEmpty, state.usernameError)
        assertEquals(ValidationError.EmailEmpty, state.emailError)
        assertEquals(ValidationError.PasswordEmpty, state.passwordError)
        assertEquals(ValidationError.ConfirmPasswordEmpty, state.confirmPasswordError)
    }

    @Test
    fun register_validData_hasNoErrors() {
        val vm = viewModel()
        vm.fill()
        vm.onIntent(Intent.RegisterClicked)

        val state = vm.state.value
        assertNull(state.usernameError)
        assertNull(state.emailError)
        assertNull(state.passwordError)
        assertNull(state.confirmPasswordError)
    }

    @Test
    fun register_passwordsDoNotMatch_setsConfirmError() {
        val vm = viewModel()
        vm.fill(confirm = "different1")
        vm.onIntent(Intent.RegisterClicked)

        assertEquals(ValidationError.PasswordsDoNotMatch, vm.state.value.confirmPasswordError)
        assertNull(vm.state.value.passwordError)
    }

    @Test
    fun register_invalidEmailAndWeakPassword() {
        val vm = viewModel()
        vm.fill(email = "not-an-email", password = "abcdef", confirm = "abcdef")
        vm.onIntent(Intent.RegisterClicked)

        assertEquals(ValidationError.EmailInvalid, vm.state.value.emailError)
        assertEquals(ValidationError.PasswordNoDigit, vm.state.value.passwordError)
    }

    @Test
    fun typingInField_clearsOnlyThatFieldError() {
        val vm = viewModel()
        vm.onIntent(Intent.RegisterClicked)

        vm.onIntent(Intent.EmailChanged("emily@example.com"))

        assertNull(vm.state.value.emailError)
        assertEquals(ValidationError.UsernameEmpty, vm.state.value.usernameError)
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
    fun backAndSignIn_sendNavigateBack() = runTest {
        val vm = viewModel()
        vm.onIntent(Intent.BackClicked)
        assertEquals(Effect.NavigateBack, vm.effect.first())

        vm.onIntent(Intent.SignInClicked)
        assertEquals(Effect.NavigateBack, vm.effect.first())
    }
}