package xyz.rytikov.notilog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice

import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import xyz.rytikov.notilog.data.AppNotificationCount
import xyz.rytikov.notilog.notifications.service.NotificationService
import xyz.rytikov.notilog.ui.theme.NotinLogTheme

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    @Test
    fun appName_isDisplayed() {
        composeTestRule.setContent {
            NotinLogTheme {
                StartHere(appCounts = emptyList())
            }
        }

        composeTestRule.onNodeWithText("noti.log").assertIsDisplayed()
    }

    @Test
    fun permissionBanner_notGranted_showsCorrectStatus() {
        composeTestRule.setContent {
            NotinLogTheme {
                OnOffPermissionCheck()
            }
        }
        composeTestRule.onNodeWithText("No Notification access").assertIsDisplayed()
    }

    @Test
    fun permissionBanner_granted_showsCorrectStatus() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        device.executeShellCommand(
            "settings put secure enabled_notification_listeners ${context.packageName}/" +
                    "${NotificationService::class.qualifiedName}"
        )

        composeTestRule.setContent {
            NotinLogTheme {
                OnOffPermissionCheck()
            }
        }
        composeTestRule.onNodeWithText("Allowed Notification").assertIsDisplayed()
    }

    @Test
    fun notificationList_displaysItems() {
        val testData = listOf(
            AppNotificationCount("verify.test.app", "Test App", 5)
        )

        composeTestRule.setContent {
            NotinLogTheme {
                StartHere(appCounts = testData)
            }
        }

        composeTestRule.onNodeWithText("Test App").assertIsDisplayed()
        composeTestRule.onNodeWithText("verify.test.app").assertIsDisplayed()
        composeTestRule.onNodeWithText("Notifications: 5").assertIsDisplayed()
    }
}
