package com.lyubovka.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ChatScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test fun unconfiguredLoginFailsClosed() {
        rule.setContent { MaterialTheme { LoginScreen(AuthState.Locked, false, false, {}, { _, _ -> error("must not be called") }) } }
        rule.onNodeWithTag("login_button").assertIsNotEnabled()
        rule.onNodeWithTag("auth_error").assertIsDisplayed()
        rule.onNodeWithTag("messages").assertDoesNotExist()
    }

    @Test fun loginFormSubmitsAndClearsPassword() {
        var submitted = false
        rule.setContent {
            MaterialTheme {
                LoginScreen(AuthState.Locked, true, false, {}, { login, password ->
                    assertEquals("sample_1", login)
                    assertEquals("test-password", password)
                    submitted = true
                })
            }
        }
        rule.onNodeWithTag("login_input").performTextInput("sample_1")
        rule.onNodeWithTag("password_input").performTextInput("test-password")
        rule.onNodeWithTag("login_button").performClick()
        rule.runOnIdle { check(submitted) }
        rule.onNodeWithTag("login_button").assertIsNotEnabled()
    }
}
