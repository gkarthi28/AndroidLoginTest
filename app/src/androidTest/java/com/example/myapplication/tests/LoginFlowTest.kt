package com.example.myapplication.tests

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
import com.example.myapplication.stubs.FakeLoginViewModel
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginFlowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var navController: TestNavHostController
    private lateinit var fakeViewModel: FakeLoginViewModel

    @Before
    fun setup() {
        navController = TestNavHostController(InstrumentationRegistry.getInstrumentation().targetContext)
        navController.navigatorProvider.addNavigator(ComposeNavigator())
        fakeViewModel = FakeLoginViewModel()

        composeTestRule.setContent {
            NavHost(navController = navController, startDestination = "login") {
                composable("login") { LoginScreen(navController, fakeViewModel) }
                composable("success") { SuccessScreen(navController, fakeViewModel) }
            }
        }
    }

    @Test
    fun successfulLogin_navigatesToSuccessScreen() {
        val loginScreenActions = LoginScreenActions(composeTestRule)

        loginScreenActions
            .enterUsername("karthik")
            .enterPassword("1234")
            .clickLogin()

        // Instead of checking the nav controller's back stack,
        // we assert that the content of the success screen is visible.
        // This is a more robust way to test navigation.
        composeTestRule.waitUntil(timeoutMillis = 2000) {
            composeTestRule.onAllNodesWithText("Login Successful!").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Login Successful!").assertIsDisplayed()
    }

    @Test
    fun successfulLogout_navigatesToLoginScreen() {
        val loginScreenActions = LoginScreenActions(composeTestRule)

        // Log in first
        loginScreenActions
            .enterUsername("karthik")
            .enterPassword("1234")
            .clickLogin()

        // We should be on the success screen, check for its content
        composeTestRule.waitUntil(timeoutMillis = 2000) {
            composeTestRule.onAllNodesWithText("Login Successful!").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("Login Successful!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Logout").performClick()
        composeTestRule.onNodeWithText("Username").assertIsDisplayed()
    }
}
