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
import androidx.compose.ui.test.assertIsOn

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
            .onNodeWithText(message)
            .assertExists()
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

    fun assertRememberedIschecked(isChecked: Boolean) = apply {
        composeRule
            .onNodeWithTag(LoginTestTag.REMEMBER_ME_CHECKBOX)
            .assertIsOn()
           }

}
