package com.example.myapplication.tests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.testing.TestNavHostController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.LoginScreen
import com.example.myapplication.SuccessScreen
import com.example.myapplication.actions.LoginScreenActions
import com.example.myapplication.actions.SuccessScreenActions
import com.example.myapplication.stubs.FakeLoginViewModel
import com.example.myapplication.testtags.LoginTestTag
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var fakeViewModel: FakeLoginViewModel
    private lateinit var loginScreenActions: LoginScreenActions
    private lateinit var successScreenActions: SuccessScreenActions
    private lateinit var navController: TestNavHostController

    @Before
    fun setup() {
        fakeViewModel = FakeLoginViewModel()
        loginScreenActions = LoginScreenActions(composeRule)
        successScreenActions = SuccessScreenActions(composeRule)
        navController = TestNavHostController(InstrumentationRegistry.getInstrumentation().targetContext)
        navController.navigatorProvider.addNavigator(ComposeNavigator())

        composeRule.setContent {
            NavHost(navController = navController, startDestination = "login") {
                composable("login") { LoginScreen(navController, fakeViewModel) }
                composable("success") { SuccessScreen(navController, fakeViewModel) }
            }
        }
    }

    @Test
    fun initialState_isCorrect() {
        fakeViewModel.resetState()
        Thread.sleep(10000);
        loginScreenActions.assertUsernameValue("")
        loginScreenActions.assertRememberedIsOff()
        loginScreenActions.assertLoginButtonEnabled()
    }

    @Test
    fun loginScreen_displaysAllUIElements() {
        loginScreenActions = LoginScreenActions(composeRule)
        loginScreenActions.assertUsernameFieldExists()
        loginScreenActions.assertPasswordFieldExists()
        loginScreenActions.assertRememberMeCheckboxExists()
        loginScreenActions.assertLoginButtonExists()
        loginScreenActions.assertLoadingIndicatorDoesNotExist()
        loginScreenActions.assertErrorTextDoesNotExist()

    }

    @Test
    fun loginScreen_userCanTypeInFields() {
        loginScreenActions = LoginScreenActions(composeRule)

        loginScreenActions.enterUsername("user")
        loginScreenActions.assertUsernameValue("user")
        loginScreenActions.enterPassword("pass")


    }

    @Test
    fun loginScreen_loadingStateDisablesButton() {
       loginScreenActions = LoginScreenActions(composeRule)
        fakeViewModel.setLoading()
        loginScreenActions.assertLoginButtonDisabled()
        loginScreenActions.assertLoadingIndicatorExists()


    }

    @Test
    fun login_shows_loading() {
        fakeViewModel.setLoading()
        loginScreenActions
            .assertLoadingVisible()
            .assertLoginButtonDisabled()
    }

    @Test
    fun login_shows_error_message() {
        fakeViewModel.setError("Invalid credentials")
        loginScreenActions
            .assertErrorDisplayed("Invalid credentials")
    }

    @Test
    fun login_shows_locked_message() {
        fakeViewModel.setLocked()
        composeRule.onNodeWithText("Account locked after 3 failed attempts").assertIsDisplayed()
    }

    @Test
    fun login_shows_offline_message() {
        fakeViewModel.setOffline()
        composeRule.onNodeWithText("No internet connection").assertIsDisplayed()
    }

    @Test
    fun remember_me_toggle_updates_state() {
        loginScreenActions
            .toggleRememberMe()
        loginScreenActions.assertRememberedIsOn()
    }

    @Test
    fun credentials_are_prefilled_when_remembered() {
        fakeViewModel.setCredentialsLoaded("karthik", "1234")
        loginScreenActions.assertUsernameValue("karthik")
        loginScreenActions.assertRememberedIsOn()
    }

     @Test
    fun login_afterLockOutReset() {
        fakeViewModel.setLocked()
        loginScreenActions.assertLockedTextDisplayed("Account locked after 3 failed attempts")
        fakeViewModel.setUnlocked()
        loginScreenActions.enterUsername("karthik")
        loginScreenActions.enterPassword("1234")
        loginScreenActions.clickLogin()
         successScreenActions.assertAppBarTitleIsDisplayed()

    }




}
