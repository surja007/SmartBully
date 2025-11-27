package com.cyberguardian.app.presentation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.cyberguardian.app.presentation.screens.dashboard.DashboardScreen
import com.cyberguardian.app.presentation.theme.SmartBullyTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
class DashboardScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun dashboardScreen_displaysTitle() {
        composeTestRule.setContent {
            SmartBullyTheme {
                DashboardScreen(
                    onNavigateToLogs = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithText("SmartBully").assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_displaysProtectionStatus() {
        composeTestRule.setContent {
            SmartBullyTheme {
                DashboardScreen(
                    onNavigateToLogs = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Protection Status").assertIsDisplayed()
    }

    @Test
    fun dashboardScreen_displaysWeeklySummary() {
        composeTestRule.setContent {
            SmartBullyTheme {
                DashboardScreen(
                    onNavigateToLogs = {},
                    onNavigateToSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Weekly Summary").assertIsDisplayed()
    }
}
