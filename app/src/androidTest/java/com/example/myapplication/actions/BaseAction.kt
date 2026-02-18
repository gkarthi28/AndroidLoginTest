package com.example.myapplication.actions

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput

open class BaseAction( open val composeRule: ComposeTestRule) {

    open fun enterInputField(testTag: String, text: String) {
        composeRule.onNodeWithTag(testTag).performTextClearance()
        composeRule.onNodeWithTag(testTag).performTextInput(text)
    }

    open fun toggleCheckBox(testTag: String, isChecked: Boolean) {
        val node = composeRule.onNodeWithTag(testTag).fetchSemanticsNode()
        val isCurrentlyChecked = node.config.getOrNull(SemanticsProperties.ToggleableState) == ToggleableState.On
        if (isChecked != isCurrentlyChecked) {
            composeRule.onNodeWithTag(testTag).performClick()
        }
    }

    open fun clickButton(testTag: String) {
        composeRule.onNodeWithTag(testTag).performClick()

    }
}
