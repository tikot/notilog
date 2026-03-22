package xyz.rytikov.notilog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ExcludedApps")
data class ExcludedApp(
    @PrimaryKey
    val packageName: String
)
