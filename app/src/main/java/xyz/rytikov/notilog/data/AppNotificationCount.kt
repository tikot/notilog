package xyz.rytikov.notilog.data

data class AppNotificationCount(
    val packageName: String,
    val appName: String?,
    val count: Int
)
