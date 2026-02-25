package com.example.myapplication.tests

import android.annotation.SuppressLint
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SuccessScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var navController: TestNavHostController
    private lateinit var successScreenActions : SuccessScreenActions
    private lateinit var loginScreenActions : LoginScreenActions



    @SuppressLint("ViewModelConstructorInComposable")
    @Before
    fun setup() {
        loginScreenActions = LoginScreenActions(composeRule)
        successScreenActions = SuccessScreenActions(composeRule)
        navController = TestNavHostController(InstrumentationRegistry.getInstrumentation().targetContext)
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        composeRule.setContent {
            NavHost(navController = navController, startDestination = "success") {
                composable("success") { SuccessScreen(navController, FakeLoginViewModel()) }
                composable("login") { LoginScreen(navController, FakeLoginViewModel()) }
            }
        }

    }

    @Test
    fun successScreen_displaysSuccessMessage() {
        successScreenActions.assertSuccessScreenIsDisplayed()
    }

    @Test
    fun successScreen_displaysAppBarTitle() {
        successScreenActions.assertAppBarTitleIsDisplayed()
    }

    @Test
    fun successScreen_logoutButtonNavigatesToLogin() {
        successScreenActions.assertLogOutButtonIsDisplayed()
        successScreenActions.logOutButtonClick()
        loginScreenActions.assertLoginButtonExists()

    }
}
