package xyz.rytikov.notilog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import xyz.rytikov.notilog.data.ExcludedApp
import xyz.rytikov.notilog.ui.theme.NotinLogTheme

@RunWith(AndroidJUnit4::class)
class ExcludedAppsActivityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun excludedAppsScreen_displaysInitialList() {
        val testApps = listOf(
            ExcludedApp("verify.example.app1"),
            ExcludedApp("verify.example.app2")
        )

        composeTestRule.setContent {
            NotinLogTheme {
                ExcludedAppsScreen(
                    excludedApps = testApps,
                    onAddApp = {},
                    onRemoveApp = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithText("verify.example.app1").assertIsDisplayed()
        composeTestRule.onNodeWithText("verify.example.app2").assertIsDisplayed()
    }

    @Test
    fun addApp_callsOnAddApp() {
        var addedPackage = ""
        composeTestRule.setContent {
            NotinLogTheme {
                ExcludedAppsScreen(
                    excludedApps = emptyList(),
                    onAddApp = { addedPackage = it },
                    onRemoveApp = {},
                    onBack = {}
                )
            }
        }

        val testPackage = "verify.new.app"
        composeTestRule.onNodeWithText("Package Name").performTextInput(testPackage)
        composeTestRule.onNodeWithContentDescription("Add").performClick()

        assertEquals(testPackage, addedPackage)
    }

    @Test
    fun removeApp_callsOnRemoveApp() {
        var removedPackage = ""
        val testApps = listOf(ExcludedApp("verify.remove.me"))

        composeTestRule.setContent {
            NotinLogTheme {
                ExcludedAppsScreen(
                    excludedApps = testApps,
                    onAddApp = {},
                    onRemoveApp = { removedPackage = it },
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Remove").performClick()

        assertEquals("verify.remove.me", removedPackage)
    }

    @Test
    fun backButton_callsOnBack() {
        var backClicked = false
        composeTestRule.setContent {
            NotinLogTheme {
                ExcludedAppsScreen(
                    excludedApps = emptyList(),
                    onAddApp = {},
                    onRemoveApp = {},
                    onBack = { backClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(true, backClicked)
    }
}
