package xyz.rytikov.notilog.data.repository

import kotlinx.coroutines.flow.Flow
import xyz.rytikov.notilog.data.AppNotificationCount
import xyz.rytikov.notilog.data.ExcludedApp
import xyz.rytikov.notilog.data.NotificationDao
import xyz.rytikov.notilog.data.NotificationExtras
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultNotinRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    suspend fun deleteNotificationsOlderThan(timestamp: Long) {
        val notificationsToDelete = notificationDao.getNotificationsOlderThanNonFlow(timestamp)
        notificationsToDelete.forEach { notification ->
            deleteNotificationImages(notification)
        }
        notificationDao.deleteNotificationsOlderThan(timestamp)
    }

    suspend fun insertNotification(notification: NotificationExtras) {
        if (notificationDao.isAppExcludedNonFlow(notification.packageName)) {
            // Clean up if excluded but we have created them already TODO move
            deleteNotificationImages(notification)
            return
        }
        notificationDao.insertNotification(notification)

        // Automatically clean up old notifications on every insert
        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
        deleteNotificationsOlderThan(thirtyDaysAgo)
    }

    private fun deleteNotificationImages(notification: NotificationExtras) {
        notification.largeIconPath?.let { File(it).delete() }
        notification.extraPicturePath?.let { File(it).delete() }
    }

    suspend fun deleteAppNotifications(packageName: String) {
        notificationDao.deleteAppNotifications(packageName)
    }

    fun getAppNotificationCounts(): Flow<List<AppNotificationCount>> {
        return notificationDao.getAppNotificationCounts()
    }

    fun getNotificationsByPackage(packageName: String): Flow<List<NotificationExtras>> {
        return notificationDao.getNotificationsByPackage(packageName)
    }

    suspend fun excludeApp(packageName: String) {
        notificationDao.excludeApp(ExcludedApp(packageName))
    }

    suspend fun includeApp(packageName: String) {
        notificationDao.includeApp(ExcludedApp(packageName))
    }

    fun isAppExcluded(packageName: String): Flow<Boolean> {
        return notificationDao.isAppExcluded(packageName)
    }

    fun getExcludedApps(): Flow<List<ExcludedApp>> {
        return notificationDao.getExcludedApps()
    }

}
