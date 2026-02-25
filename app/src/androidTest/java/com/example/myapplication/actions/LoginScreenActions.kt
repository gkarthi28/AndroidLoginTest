package com.example.myapplication.actions

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import com.example.myapplication.testtags.LoginTestTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains

class LoginScreenActions(private val composeRule: ComposeTestRule) {

    private fun enterInputField(testTag: String, text: String) {
        composeRule.onNodeWithTag(testTag).performTextClearance()
        composeRule.onNodeWithTag(testTag).performTextInput(text)
    }

    private fun toggleCheckBox(testTag: String) {
        composeRule.onNodeWithTag(testTag).performClick()
    }

    private fun clickButton(testTag: String) {
        composeRule.onNodeWithTag(testTag).performClick()
    }

    fun enterUsername(username: String) = apply {
        enterInputField(LoginTestTag.USERNAME_FIELD, username)
    }

    fun enterPassword(password: String) = apply {
        enterInputField(LoginTestTag.PASSWORD_FIELD, password)
    }

    fun toggleRememberMe() = apply {
        toggleCheckBox(LoginTestTag.REMEMBER_ME_CHECKBOX)
    }

    fun clickLogin() = apply {
        clickButton(LoginTestTag.LOGIN_BUTTON)
    }

    fun assertLoginButtonEnabled() = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.LOGIN_BUTTON)
            .assertIsEnabled()
    }

    fun assertLoginButtonDisabled() = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.LOGIN_BUTTON)
            .assertIsNotEnabled()
    }

    fun assertLoadingVisible() = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.LOADING_INDICATOR)
            .assertIsDisplayed()
    }

    fun assertErrorDisplayed(message: String) = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.ERROR_TEXT)
            .assertIsDisplayed()
        composeRule
            .onNodeWithTag(LoginTestTag.ERROR_TEXT)
            .assertTextContains(message)
    }

    fun assertLockedTextDisplayed(message: String) = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.LOCKED_TEXT)
            .assertIsDisplayed()
        composeRule
            .onNodeWithTag(LoginTestTag.LOCKED_TEXT)
            .assertTextContains(message)

    }

    fun assertUsernameValue(value: String) = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.USERNAME_FIELD)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(value)))
    }

    fun assertpasswordValue(value: String) = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.PASSWORD_FIELD)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(value)))
    }

    fun assertRememberedIsOn() = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.REMEMBER_ME_CHECKBOX)
            .assertIsOn()
           }

    fun assertRememberedIsOff() = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.REMEMBER_ME_CHECKBOX)
            .assertIsOff()
    }

    fun assertLoginButtonExists() {
        composeRule
            .onNodeWithTag(LoginTestTag.LOGIN_BUTTON)
            .assertExists()
    }

    fun assertUsernameFieldExists(){
        composeRule
            .onNodeWithTag(LoginTestTag.USERNAME_FIELD)
            .assertExists()

    }

    fun assertPasswordFieldExists(){
        composeRule
            .onNodeWithTag(LoginTestTag.PASSWORD_FIELD)
            .assertExists()

    }

    fun assertLoadingIndicatorExists(){
        composeRule
            .onNodeWithTag(LoginTestTag.LOADING_INDICATOR)
            .assertExists()
    }

    fun assertErrorTextDoesNotExist(){
        composeRule
            .onNodeWithTag(LoginTestTag.ERROR_TEXT)
            .assertDoesNotExist()
    }
    fun assertRememberMeCheckboxExists(){
        composeRule
            .onNodeWithTag(LoginTestTag.REMEMBER_ME_CHECKBOX)
            .assertExists()
    }

    fun assertLoadingIndicatorDoesNotExist(){
        composeRule
            .onNodeWithTag(LoginTestTag.LOADING_INDICATOR)
            .assertDoesNotExist()
    }


}
