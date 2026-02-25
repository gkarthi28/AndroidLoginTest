package com.example.myapplication.actions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.myapplication.stubs.FakeLoginViewModel
import com.example.myapplication.testtags.SuccessTestTag
import org.junit.Before

class SuccessScreenActions(composeRule: ComposeTestRule) : BaseAction(composeRule) {

    fun assertSuccessScreenIsDisplayed() {
        composeRule.onNodeWithText("Login Successful!").assertIsDisplayed()
    }
    fun assertAppBarTitleIsDisplayed() {
        composeRule.onNodeWithText(SuccessTestTag.appBarTitle).assertIsDisplayed()
    }

    fun assertLogOutButtonIsDisplayed() {
        composeRule.onNodeWithText(SuccessTestTag.logoutButton).assertIsDisplayed()

    }

    fun logOutButtonClick() {
       composeRule.onNodeWithText(SuccessTestTag.logoutButton).performClick()
    }


}