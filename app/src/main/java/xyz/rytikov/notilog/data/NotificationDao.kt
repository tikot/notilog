package xyz.rytikov.notilog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    @Insert
    suspend fun insertNotification(notification: NotificationExtras): Long

    @Query("DELETE FROM NotificationExtras WHERE packageName = :packageName")
    suspend fun deleteAppNotifications(packageName: String)

    @Query(
        "SELECT packageName, appName, COUNT(*) as count FROM NotificationExtras " +
                "GROUP BY packageName ORDER BY MAX(timestamp) DESC"
    )
    fun getAppNotificationCounts(): Flow<List<AppNotificationCount>>

    @Query(
        "SELECT * FROM NotificationExtras WHERE packageName = :packageName " +
                "ORDER BY id DESC"
    )
    fun getNotificationsByPackage(packageName: String): Flow<List<NotificationExtras>>

    @Query("DELETE FROM NotificationExtras WHERE timestamp < :timestamp")
    suspend fun deleteNotificationsOlderThan(timestamp: Long)

    @Query("SELECT * FROM NotificationExtras WHERE timestamp < :timestamp")
    suspend fun getNotificationsOlderThanNonFlow(timestamp: Long): List<NotificationExtras>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun excludeApp(app: ExcludedApp)

    @Delete
    suspend fun includeApp(app: ExcludedApp)

    @Query("SELECT * FROM ExcludedApps")
    fun getExcludedApps(): Flow<List<ExcludedApp>>

    @Query("SELECT EXISTS(SELECT 1 FROM ExcludedApps WHERE packageName = :packageName)")
    fun isAppExcluded(packageName: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM ExcludedApps WHERE packageName = :packageName)")
    suspend fun isAppExcludedNonFlow(packageName: String): Boolean
}
