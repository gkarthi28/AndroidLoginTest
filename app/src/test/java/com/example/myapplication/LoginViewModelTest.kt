package com.example.myapplication

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val authRepository: AuthRepository = mockk(relaxed = true)
    private val networkMonitor: NetworkMonitor = mockk()
    private lateinit var isConnected: MutableStateFlow<Boolean>
    private val savedStateHandle = SavedStateHandle()

    private lateinit var vm: LoginViewModel

    @Before
    fun setup() {
        isConnected = MutableStateFlow(true)
        every { networkMonitor.isConnected } returns isConnected
        coEvery { authRepository.getRememberedCredentials() } returns null
        vm = LoginViewModel(authRepository, networkMonitor, savedStateHandle)
        clearMocks(authRepository, answers = false)
    }

    private fun launchLogin(
        username: String = "user",
        password: String = "pass",
        rememberMe: Boolean = false
    ) {
        vm.login(username, SecureString.fromString(password), rememberMe)
    }

    @Test
    fun `login with valid credentials should emit success state`() = runTest {

        coEvery { authRepository.login("user", any()) } answers {
            val pass = secondArg<SecureString>()
            if (pass.contentEquals("pass")) Result.success(true) 
            else Result.failure(Exception("Invalid"))
        }

        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)

            launchLogin("user", "pass", rememberMe = false)
            advanceUntilIdle()

            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Success)

            coVerify(exactly = 1) { authRepository.login("user", any()) }
            coVerify(exactly = 0) { authRepository.saveRememberMe(any(), any()) }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login with invalid credentials should emit error state`() = runTest {
        coEvery { authRepository.login("user", any()) } returns
                Result.failure(IllegalArgumentException("Invalid credentials"))
        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)

            launchLogin("user", "bad", rememberMe = false)
            advanceUntilIdle()

            assert(awaitItem() is LoginUiState.Loading)
            val state = awaitItem()
            assert(state is LoginUiState.Error)
            assert((state as LoginUiState.Error).message.contains("Invalid credentials"))

            coVerify(exactly = 1) { authRepository.login("user", any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login when offline should emit offline state immediately`() = runTest {

        isConnected.value = false
        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)
            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Offline)
            coVerify(exactly = 0) { authRepository.login(any(), any()) }
            coVerify(exactly = 0) { authRepository.saveRememberMe(any(), any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login should lock account after three failed attempts`() = runTest {

        coEvery { authRepository.login(any(), any()) } returns
                Result.failure(RuntimeException("Nope"))
        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)
            repeat(2) {
                launchLogin()
                advanceUntilIdle()
                assert(awaitItem() is LoginUiState.Loading)
                assert(awaitItem() is LoginUiState.Error)
            }

            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Locked)
            coVerify(exactly = 3) { authRepository.login("user", any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login when already locked should not call repository`() = runTest {

        coEvery { authRepository.login(any(), any()) } returns Result.failure(RuntimeException("Nope"))
        repeat(3) { launchLogin(); advanceUntilIdle() } // lock it
        clearMocks(authRepository, answers = false)
        vm.uiState.test {
            awaitItem()
            launchLogin()
            advanceUntilIdle()
            expectNoEvents()
            coVerify(exactly = 0) { authRepository.login(any(), any()) }
        }
    }

    @Test
    fun `successful login should reset failed attempts counter`() = runTest {
        coEvery { authRepository.login("user", any()) } returns
                Result.failure(RuntimeException("1")) andThen
                Result.failure(RuntimeException("2")) andThen
                Result.success(true) andThen
                Result.failure(RuntimeException("3")) andThen
                Result.failure(RuntimeException("4"))


        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)
            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Error)
            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Error)
            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Success)

            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Error)

            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            assert(awaitItem() is LoginUiState.Error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login with remember me true should save credentials`() = runTest {

        coEvery { authRepository.login("user", any()) } returns Result.success(true)
        coEvery { authRepository.saveRememberMe("user", any()) } just Runs
        launchLogin("user", "pass", rememberMe = true)
        advanceUntilIdle()
        coVerify(exactly = 1) { authRepository.saveRememberMe("user", any()) }
        coVerify(exactly = 1) { authRepository.login("user", any()) }
    }

    @Test
    fun `init should load remembered credentials when available`() = runTest {
        val savedPass = SecureString.fromString("savedPass")
        coEvery { authRepository.getRememberedCredentials() } returns ("savedUser" to savedPass)
        val freshVm = LoginViewModel(authRepository, networkMonitor, SavedStateHandle())
        freshVm.uiState.test {
            val first = awaitItem()
            if (first is LoginUiState.Idle) {
                runCurrent()
                val next = awaitItem()
                assert(next is LoginUiState.CredentialsLoaded)
                next as LoginUiState.CredentialsLoaded
                assert(next.username == "savedUser")
                assert(next.password.contentEquals("savedPass"))
            } else {
                assert(first is LoginUiState.CredentialsLoaded)
                first as LoginUiState.CredentialsLoaded
                assert(first.username == "savedUser")
                assert(first.password.contentEquals("savedPass"))
            }

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `login when repository throws should emit error`() = runTest {

        coEvery { authRepository.login(any(), any()) } throws RuntimeException("Boom")
        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)
            launchLogin()
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Loading)
            val next = awaitItem()
            assert(next is LoginUiState.Error)
            assert((next as LoginUiState.Error).message.contains("Boom"))
            cancelAndIgnoreRemainingEvents()
        }
    }



    @Test
    fun `resetState should only reset UI and not failed attempts`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(RuntimeException("Nope"))

        vm.uiState.test {

            assert(awaitItem() is LoginUiState.Idle)
            repeat(3) { i ->
                launchLogin()

                runCurrent()
                assert(awaitItem() is LoginUiState.Loading)

                advanceUntilIdle()
                val end = awaitItem()
                if (i < 2) {
                    assert(end is LoginUiState.Error)
                } else {
                    assert(end is LoginUiState.Locked)
                }
            }
            assert(vm.uiState.value is LoginUiState.Locked)
            vm.resetState()
            runCurrent()
            val afterReset = awaitItem()
            assert(afterReset is LoginUiState.Idle)
            launchLogin()
            runCurrent()
            val lockedAgain = awaitItem()
            assert(lockedAgain is LoginUiState.Locked)
            coVerify(exactly = 3) { authRepository.login(any(), any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `resetLockout should reset both UI state and failed attempts`() = runTest {
        coEvery { authRepository.login(any(), any()) } returns Result.failure(RuntimeException("Nope"))

        vm.uiState.test {
            assert(awaitItem() is LoginUiState.Idle)
            repeat(3) { i ->
                launchLogin()

                runCurrent()
                assert(awaitItem() is LoginUiState.Loading)

                advanceUntilIdle()
                val end = awaitItem()
                if (i < 2) assert(end is LoginUiState.Error) else assert(end is LoginUiState.Locked)
            }
            assert(vm.uiState.value is LoginUiState.Locked)
            coEvery { authRepository.login("user", any()) } returns Result.success(true)
            vm.resetLockout()
            runCurrent()
            assert(awaitItem() is LoginUiState.Idle)

            // Login again
            launchLogin()
            runCurrent()
            assert(awaitItem() is LoginUiState.Loading)
            advanceUntilIdle()
            assert(awaitItem() is LoginUiState.Success)
            coVerify(exactly = 4) { authRepository.login("user", any()) }
            cancelAndIgnoreRemainingEvents()
        }
    }


}
