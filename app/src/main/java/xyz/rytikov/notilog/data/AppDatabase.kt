package xyz.rytikov.notilog.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [NotificationExtras::class, ExcludedApp::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao
}
