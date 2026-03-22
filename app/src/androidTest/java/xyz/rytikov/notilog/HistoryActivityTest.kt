package xyz.rytikov.notilog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import xyz.rytikov.notilog.data.NotificationExtras
import xyz.rytikov.notilog.ui.theme.NotinLogTheme

/**
 * See https://github.com/cashapp/turbine for StateFlow testing
 */
@RunWith(AndroidJUnit4::class)
class HistoryActivityTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val testPackage = "verify.test.app"
    private val testAppName = "Test App"

    @Test
    fun historyScreen_displaysAppInfo() {
        composeTestRule.setContent {
            NotinLogTheme {
                NotificationHistoryScreen(
                    packageName = testPackage,
                    appName = testAppName,
                    notifications = emptyList(),
                    isExcluded = false,
                    onToggleExclusion = {},
                    onBack = {},
                    deleteHistory = {}
                )
            }
        }

        composeTestRule.onNodeWithText(testAppName).assertIsDisplayed()
        composeTestRule.onNodeWithText(testPackage).assertIsDisplayed()
        composeTestRule.onNodeWithText("Total Notifications: 0").assertIsDisplayed()
    }

    @Test
    fun historyScreen_displaysNotificationsBySections() {
        val now = System.currentTimeMillis()
        val twoDaysAgo = now - (2L * 24 * 60 * 60 * 1000)
        val notifications = listOf(
            createMockNotification(1, "Recent Title", now),
            createMockNotification(2, "Old Title", twoDaysAgo)
        )

        composeTestRule.setContent {
            NotinLogTheme {
                NotificationHistoryScreen(
                    packageName = testPackage,
                    appName = testAppName,
                    notifications = notifications,
                    isExcluded = false,
                    onToggleExclusion = {},
                    onBack = {},
                    deleteHistory = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Last 24 hours").assertIsDisplayed()
        composeTestRule.onNodeWithText("Recent Title").assertIsDisplayed()

        composeTestRule.onNodeWithText("Last week").assertIsDisplayed()
        composeTestRule.onNodeWithText("Old Title").assertIsDisplayed()
    }

    @Test
    fun toggleExclusion_callsCallback() {
        var toggled = false
        composeTestRule.setContent {
            NotinLogTheme {
                NotificationHistoryScreen(
                    packageName = testPackage,
                    appName = testAppName,
                    notifications = emptyList(),
                    isExcluded = false,
                    onToggleExclusion = { toggled = true },
                    onBack = {},
                    deleteHistory = {}
                )
            }
        }

        composeTestRule
            .onNodeWithContentDescription("Toggle save notification history")
            .assertIsOn()
            .performClick()

        assertEquals(true, toggled)
    }

    @Test
    fun deleteHistory_callsCallback() {
        var deleted = false
        composeTestRule.setContent {
            NotinLogTheme {
                NotificationHistoryScreen(
                    packageName = testPackage,
                    appName = testAppName,
                    notifications = emptyList(),
                    isExcluded = false,
                    onToggleExclusion = {},
                    onBack = {},
                    deleteHistory = { deleted = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Delete History").performClick()
        assertEquals(true, deleted)
    }

    private fun createMockNotification(id: Long, title: String, timestamp: Long):
            NotificationExtras {
        return NotificationExtras(
            id = id,
            statusKey = "key$id",
            packageName = testPackage,
            tag = null,
            isOngoing = false,
            postTime = timestamp,
            appName = testAppName,
            group = null,
            channelId = "channel",
            whenTime = timestamp,
            title = title,
            text = "Content",
            subText = null,
            bigText = null,
            infoText = null,
            summaryText = null,
            conversationTitle = null,
            largeIconPath = null,
            extraPicturePath = null,
            progress = null,
            progressMax = null,
            progressIndeterminate = null,
            isGroupConversation = null,
            removeReason = "REASON",
            timestamp = timestamp
        )
    }
}
