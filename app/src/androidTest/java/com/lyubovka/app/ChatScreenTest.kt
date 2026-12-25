package com.lyubovka.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ChatScreenTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun sendMessageLocally() {
        rule.onNodeWithTag("open_demo").performClick()
        rule.onNodeWithTag("send_button").assertIsNotEnabled()
        rule.onNodeWithTag("message_input").performTextInput("Привет")
        rule.onNodeWithTag("send_button").performClick()
        rule.onNodeWithText("Привет").assertIsDisplayed()
        rule.onNodeWithText("только локально", substring = true).assertIsDisplayed()
    }

    @Test fun themeSwitchKeepsDraft() {
        rule.onNodeWithTag("open_demo").performClick()
        rule.onNodeWithTag("message_input").performTextInput("Черновик")
        rule.onNodeWithTag("theme_button").performClick()
        rule.onNodeWithText("Черновик").assertIsDisplayed()
    }
}
