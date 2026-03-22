package xyz.rytikov.notilog.notifications.service

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.graphics.createBitmap
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import xyz.rytikov.notilog.data.NotificationExtras
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import android.app.Notification as AndroidNotification

@AndroidEntryPoint
class NotificationService : NotificationListenerService() {

    @Inject
    lateinit var repository: DefaultNotinRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun saveNotification(sbn: StatusBarNotification, reason: String? = null) {
        val notification = sbn.notification
        val extras = notification.extras

        val packageManager = applicationContext.packageManager
        val appName = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        } catch (e: Exception) {
            null
        }

        val largeIconPath = saveIconToFile(notification.getLargeIcon())

        val extraPicture = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(AndroidNotification.EXTRA_PICTURE, Bitmap::class.java)
        } else {
            @Suppress("DEPRECATION")
            extras.getParcelable(AndroidNotification.EXTRA_PICTURE)
        }
        val extraPicturePath = saveBitmapToFile(extraPicture, "extra_picture")

        val notificationExtras = NotificationExtras(
            statusKey = sbn.key,
            packageName = sbn.packageName,
            isOngoing = sbn.isOngoing,
            postTime = sbn.postTime,
            tag = sbn.tag,
            appName = appName,
            group = notification.group,
            channelId = notification.channelId,
            whenTime = notification.`when`,

            title = extras.getString(AndroidNotification.EXTRA_TITLE),
            text = extras.getCharSequence(AndroidNotification.EXTRA_TEXT)
                ?.toString(),
            subText = extras.getCharSequence(AndroidNotification.EXTRA_SUB_TEXT)
                ?.toString(),
            bigText = extras.getCharSequence(AndroidNotification.EXTRA_BIG_TEXT)
                ?.toString(),
            infoText = extras.getCharSequence(AndroidNotification.EXTRA_INFO_TEXT)
                ?.toString(),
            summaryText = extras.getCharSequence(AndroidNotification.EXTRA_SUMMARY_TEXT)
                ?.toString(),
            conversationTitle = extras.getCharSequence(
                AndroidNotification.EXTRA_CONVERSATION_TITLE
            )?.toString(),

            largeIconPath = largeIconPath,
            extraPicturePath = extraPicturePath,

            progress = extras.getInt(AndroidNotification.EXTRA_PROGRESS),
            progressMax = extras.getInt(AndroidNotification.EXTRA_PROGRESS_MAX),
            progressIndeterminate = extras.getBoolean(
                AndroidNotification.EXTRA_PROGRESS_INDETERMINATE
            ),
            isGroupConversation = extras.getBoolean(
                AndroidNotification.EXTRA_IS_GROUP_CONVERSATION
            ),
            removeReason = reason
        )

        serviceScope.launch {
            repository.insertNotification(notificationExtras)
        }
    }

    private fun saveIconToFile(icon: android.graphics.drawable.Icon?): String? {
        if (icon == null) return null
        val drawable = icon.loadDrawable(this) ?: return null
        val bitmap = drawableToBitmap(drawable)
        return saveBitmapToFile(bitmap, "icon")
    }

    private fun saveBitmapToFile(bitmap: Bitmap?, fileName: String): String? {
        if (bitmap == null) return null
        return try {
            // Using filesDir doesn't require extra permissions
            val directory = File(filesDir, "notification_images")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val file = File(directory, "${fileName}_${UUID.randomUUID()}.webp")
            FileOutputStream(file).use { out ->
                // Using WebP for better compression
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 80, out)
                } else {
                    @Suppress("DEPRECATION")
                    bitmap.compress(Bitmap.CompressFormat.WEBP, 80, out)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) {
            return drawable.bitmap
        }
        val bitmap = createBitmap(
            drawable.intrinsicWidth.coerceAtLeast(1),
            drawable.intrinsicHeight.coerceAtLeast(1)
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        super.onNotificationPosted(sbn)
        saveNotification(sbn)
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification,
        rankingMap: RankingMap?,
        reason: Int
    ) {
        super.onNotificationRemoved(sbn, rankingMap, reason)
        val theReason = when (reason) {
            REASON_APP_CANCEL -> "REASON_APP_CANCEL"
            REASON_APP_CANCEL_ALL -> "REASON_APP_CANCEL_ALL"
            REASON_ASSISTANT_CANCEL -> "REASON_ASSISTANT_CANCEL"
            REASON_CANCEL -> "REASON_CANCEL"
            REASON_CANCEL_ALL -> "REASON_CANCEL_ALL"
            REASON_CHANNEL_BANNED -> "REASON_CHANNEL_BANNED"
            REASON_CHANNEL_REMOVED -> "REASON_CHANNEL_REMOVED"
            REASON_CLEAR_DATA -> "REASON_CLEAR_DATA"
            REASON_CLICK -> "REASON_CLICK"
            REASON_ERROR -> "REASON_ERROR"
            REASON_GROUP_OPTIMIZATION -> "REASON_GROUP_OPTIMIZATION"
            REASON_GROUP_SUMMARY_CANCELED -> "REASON_GROUP_SUMMARY_CANCELED"
            REASON_LISTENER_CANCEL -> "REASON_LISTENER_CANCEL"
            REASON_LISTENER_CANCEL_ALL -> "REASON_LISTENER_CANCEL_ALL"
            REASON_LOCKDOWN -> "REASON_LOCKDOWN"
            REASON_PACKAGE_BANNED -> "REASON_PACKAGE_BANNED"
            REASON_PACKAGE_CHANGED -> "REASON_PACKAGE_CHANGED"
            REASON_PACKAGE_SUSPENDED -> "REASON_PACKAGE_SUSPENDED"
            REASON_PROFILE_TURNED_OFF -> "REASON_PROFILE_TURNED_OFF"
            REASON_SNOOZED -> "REASON_SNOOZED"
            REASON_TIMEOUT -> "REASON_TIMEOUT"
            REASON_UNAUTOBUNDLED -> "REASON_UNAUTOBUNDLED"
            REASON_USER_STOPPED -> "REASON_USER_STOPPED"
            else -> "$reason"
        }
        saveNotification(sbn, theReason)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
