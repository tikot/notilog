package xyz.rytikov.notilog.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class NotificationDaoTest {

    private lateinit var notificationDao: NotificationDao
    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()
        notificationDao = db.notificationDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

    @Test
    @Throws(Exception::class)
    fun writeAndReadNotification() = runBlocking {
        val notification = NotificationExtras(
            statusKey = "key1",
            packageName = "verify.example.app",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis(),
            appName = "Example App",
            group = null,
            channelId = "channel_id",
            whenTime = System.currentTimeMillis(),
            title = "Title",
            text = "Text",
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
            timestamp = System.currentTimeMillis()
        )
        notificationDao.insertNotification(notification)
        val notifications = notificationDao
            .getNotificationsByPackage("verify.example.app")
            .first()
        assertEquals(notifications[0].packageName, "verify.example.app")
        assertEquals(notifications[0].title, "Title")
    }

    @Test
    fun deleteAppNotifications() = runBlocking {
        val notification = NotificationExtras(
            statusKey = "key1",
            packageName = "verify.example.app",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis(),
            appName = "Example App",
            group = null,
            channelId = "channel_id",
            whenTime = System.currentTimeMillis(),
            title = "Title",
            text = "Text",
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
            timestamp = System.currentTimeMillis()
        )
        notificationDao.insertNotification(notification)
        notificationDao.deleteAppNotifications("verify.example.app")
        val notifications = notificationDao
            .getNotificationsByPackage("verify.example.app")
            .first()
        assertTrue(notifications.isEmpty())
    }

    @Test
    fun excludeAndIncludeApp() = runBlocking {
        val packageName = "verify.example.exclude"
        val excludedApp = ExcludedApp(packageName)
        
        notificationDao.excludeApp(excludedApp)
        var isExcluded = notificationDao.isAppExcluded(packageName).first()
        assertTrue(isExcluded)
        
        notificationDao.includeApp(excludedApp)
        isExcluded = notificationDao.isAppExcluded(packageName).first()
        assertFalse(isExcluded)
    }

    @Test
    fun getAppNotificationCounts() = runBlocking {
         val notification1 = NotificationExtras(
            statusKey = "key1",
            packageName = "verify.example.app1",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis(),
            appName = "App 1",
            group = null,
            channelId = "channel_id",
            whenTime = System.currentTimeMillis(),
            title = "Title 1",
            text = "Text 1",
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
            timestamp = System.currentTimeMillis()
        )
        val notification2 = NotificationExtras(
            statusKey = "key2",
            packageName = "verify.example.app1",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis(),
            appName = "App 1",
            group = null,
            channelId = "channel_id",
            whenTime = System.currentTimeMillis(),
            title = "Title 2",
            text = "Text 2",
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
            timestamp = System.currentTimeMillis()
        )
        
        notificationDao.insertNotification(notification1)
        notificationDao.insertNotification(notification2)
        
        val counts = notificationDao.getAppNotificationCounts().first()
        assertEquals(1, counts.size)
        assertEquals("verify.example.app1", counts[0].packageName)
        assertEquals(2, counts[0].count)
    }
}
