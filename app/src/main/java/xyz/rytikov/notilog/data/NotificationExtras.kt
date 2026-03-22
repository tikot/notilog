package xyz.rytikov.notilog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "NotificationExtras")
data class NotificationExtras(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /**
     * [android.service.notification.StatusBarNotification.getKey]
     */
    val statusKey: String,

    /**
     * [android.service.notification.StatusBarNotification.getPackageName]
     */
    var packageName: String,

    /**
     * [android.service.notification.StatusBarNotification.getTag]
     */
    val tag: String?,

    /**
     * Convenience method to check the notification's flags for
     * {@link [android.app.Notification.FLAG_ONGOING_EVENT]}.
     */
    val isOngoing: Boolean,

    /**
     * The time (in {@see [System.currentTimeMillis]} time) the notification was posted,
     * which may be different from {@see [android.app.Notification.when]}.
     */
    val postTime: Long,


    /**
     * Resolved application name
     */
    val appName: String?,

    /**
     * [android.app.Notification.getGroup]
     */
    val group: String?,

    /**
     * [android.app.Notification.getChannelId]
     */
    val channelId: String?,

    /**
     * [android.app.Notification.when]
     */
    val whenTime: Long?,

    /**
     * [android.app.Notification.extras]
     *
     * Text Content
     */
    val title: String?,
    val text: String?,
    val subText: String?,
    val bigText: String?,
    val infoText: String?,
    val summaryText: String?,
    val conversationTitle: String?,

    /**
     * Image/Icon File Paths
     */
    val largeIconPath: String?,
    val extraPicturePath: String?,

    /**
     * Progress Information
     */
    val progress: Int?,
    val progressMax: Int?,
    val progressIndeterminate: Boolean?,

    /**
     * Other Flags
     */
    val isGroupConversation: Boolean?,

    /**
     * Reason for notification removal
     * [android.service.notification.NotificationListenerService.onNotificationRemoved]
     * */
    val removeReason: String? = null,

    /**
     * Timestamp of the notification
     */
    val timestamp: Long = System.currentTimeMillis(),

    )
