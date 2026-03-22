package xyz.rytikov.notilog

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import dagger.hilt.android.AndroidEntryPoint
import xyz.rytikov.notilog.data.NotificationExtras
import xyz.rytikov.notilog.ui.theme.NotinLogTheme
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class HistoryActivity : ComponentActivity() {

    private val viewModel: HistoryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: ""
        val appName = intent.getStringExtra(EXTRA_APP_NAME) ?: getString(R.string.history_title)

        setContent {
            NotinLogTheme {
                val notifications by viewModel.notifications.collectAsState()
                val isExcluded by viewModel.isExcluded.collectAsState()
                NotificationHistoryScreen(
                    packageName = packageName,
                    appName = appName,
                    notifications = notifications,
                    isExcluded = isExcluded,
                    onToggleExclusion = { viewModel.toggleExclusion() },
                    onBack = { finish() },
                    deleteHistory = {
                        viewModel.deleteAppNotifications()
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_APP_NAME = "extra_app_name"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationHistoryScreen(
    packageName: String,
    appName: String,
    notifications: List<NotificationExtras>,
    isExcluded: Boolean,
    onToggleExclusion: () -> Unit,
    onBack: () -> Unit,
    deleteHistory: () -> Unit
) {
    val now = System.currentTimeMillis()
    val twentyFourHoursAgo = now - (24L * 60 * 60 * 1000)
    val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)

    val (last24h, olderThan24h) = notifications.partition { it.timestamp >= twentyFourHoursAgo }
    val (lastWeek, lastMonth) = olderThan24h.partition { it.timestamp >= sevenDaysAgo }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                actions = {
                    IconButton(onClick = {
                        deleteHistory()
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.delete_history)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues( 16.dp, 0.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                AppInfoHeader(packageName, appName, notifications, isExcluded, onToggleExclusion)
            }

            if (last24h.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.last_24_hours)) }
                items(last24h) { NotificationItem(it) }
            }

            if (lastWeek.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.last_week)) }
                items(lastWeek) { NotificationItem(it) }
            }

            if (lastMonth.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.last_30_days)) }
                items(lastMonth) { NotificationItem(it) }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun AppInfoHeader(
    packageName: String,
    appName: String,
    notifications: List<NotificationExtras>,
    isExcluded: Boolean,
    onToggleExclusion: () -> Unit
) {
    val context = LocalContext.current
    val icon = remember(packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(packageName)
        }.getOrNull()
    }

    val naText = stringResource(R.string.n_a)
    val lastNotificationTime = remember(notifications, naText) {
        notifications.firstOrNull()?.timestamp?.let {
            SimpleDateFormat("MMM dd, hh:mm:ss a", Locale.getDefault()).format(Date(it))
        } ?: naText
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Image(
                        bitmap = icon.toBitmap().asImageBitmap(),
                        contentDescription = stringResource(R.string.app_icon_description),
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = stringResource(R.string.app_icon_description),
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    SelectionContainer {
                        Text(
                            text = packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                .copy(alpha = 0.7f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.total_notifications, notifications.size),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = stringResource(R.string.last_notification, lastNotificationTime),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.1f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.save_notification_history),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isExcluded) {
                            stringResource(R.string.currently_disabled_for_this_app)
                        } else {
                            stringResource(R.string.currently_enabled_for_this_app)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
                val toggleSaveDescription = stringResource(R.string.toggle_save_notification_history)
                Switch(
                    modifier = Modifier.semantics {
                        contentDescription = toggleSaveDescription
                    },
                    checked = !isExcluded,
                    onCheckedChange = { onToggleExclusion() }
                )
            }
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationExtras) {
    var expanded by remember { mutableStateOf(false) }
    val timeFormatted = remember(notification.timestamp) {
        SimpleDateFormat("hh:mm a", Locale.getDefault())
            .format(Date(notification.timestamp))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    notification.largeIconPath?.let { path ->
                        val bitmap = remember(path) {
                            runCatching {
                                if (File(path).exists()) {
                                    BitmapFactory.decodeFile(path)
                                } else null
                            }.getOrNull()
                        }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = stringResource(
                                    R.string.large_icon_description
                                ),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(MaterialTheme.shapes.small),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                    }

                    SelectionContainer(modifier = Modifier.weight(1f)) {
                        notification.title?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (expanded) {
                            Icons.Default.ExpandLess
                        } else {
                            Icons.Default.ExpandMore
                        },
                        contentDescription = if (expanded) {
                            stringResource(R.string.show_less)
                        } else {
                            stringResource(R.string.show_more)
                        }
                    )
                }
            }

            SelectionContainer {
                Column {
                    notification.text?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    notification.subText?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            notification.extraPicturePath?.let { path ->
                val bitmap = remember(path) {
                    runCatching {
                        if (File(path).exists()) {
                            BitmapFactory.decodeFile(path)
                        } else null
                    }.getOrNull()
                }
                if (bitmap != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = stringResource(
                            R.string.notification_picture_description
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Text(
                text = stringResource(
                    R.string.reason_label,
                    notification.removeReason ?: stringResource(R.string.unknown)
                ),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (expanded) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                SelectionContainer {
                    Column {
                        DetailItem("ID", notification.id.toString())
                        DetailItem("Status Key", notification.statusKey)
                        DetailItem("Is Ongoing", notification.isOngoing.toString())
                        DetailItem(
                            "Post Time",
                            "${notification.postTime} " +
                                    "(${notification.postTime.toTimeString()})"
                        )
                        notification.tag?.let {
                            DetailItem("Tag", it)
                        }
                        notification.group?.let {
                            DetailItem("Group", it)
                        }
                        notification.channelId?.let {
                            DetailItem("Channel ID", it)
                        }
                        notification.isGroupConversation?.let {
                            DetailItem(
                                "Is Group Conv",
                                it.toString()
                            )
                        }

                        notification.bigText?.let {
                            DetailItem("Big Text", it)
                        }
                        notification.infoText?.let {
                            DetailItem("Info Text", it)
                        }
                        notification.summaryText?.let {
                            DetailItem("Summary Text", it)
                        }
                        notification.conversationTitle?.let {
                            DetailItem("Conv. Title", it)
                        }

                        notification.extraPicturePath?.let {
                            DetailItem("Extra Picture Path", it)
                        }
                        notification.largeIconPath?.let {
                            DetailItem("Large Icon Path", it)
                        }

                        if (notification.progress != null || notification.progressMax != null) {
                            DetailItem(
                                "Progress",
                                "${notification.progress ?: 0} / " +
                                        "${notification.progressMax ?: 0} " +
                                        "(Indeterminate: ${notification.progressIndeterminate})"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

fun Long.toTimeString(): String {
    val date = Date(this)
    val format = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault())
    return format.format(date)
}

@PreviewLightDark
@Composable
fun NotificationHistoryScreenPreview() {
    val mockNotifications = listOf(
        NotificationExtras(
            id = 1,
            statusKey = "key1",
            packageName = "com.example.app",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis(),
            appName = "Example App",
            group = null,
            channelId = "default",
            whenTime = System.currentTimeMillis(),
            title = "New Message",
            text = "Hello, how are you doing today? Just wanted to check in and see if you had " +
                    "some time to talk about the project.",
            subText = "Chat",
            bigText = null,
            infoText = null,
            summaryText = null,
            conversationTitle = null,
            largeIconPath = null,
            extraPicturePath = null,
            progress = null,
            progressMax = null,
            progressIndeterminate = null,
            isGroupConversation = false,
            removeReason = "REASON_CLICK",
            timestamp = System.currentTimeMillis()
        ),
        NotificationExtras(
            id = 2,
            statusKey = "key2",
            packageName = "com.example.app",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis() - 3600000,
            appName = "Example App",
            group = null,
            channelId = "default",
            whenTime = System.currentTimeMillis() - 3600000,
            title = "System Update",
            text = "A new system update is available for your device.",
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
            isGroupConversation = false,
            removeReason = "REASON_CANCEL",
            timestamp = System.currentTimeMillis() - 3600000
        ),
        NotificationExtras(
            id = 3,
            statusKey = "key3",
            packageName = "com.example.app",
            tag = null,
            isOngoing = false,
            postTime = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000),
            appName = "Example App",
            group = null,
            channelId = "default",
            whenTime = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000),
            title = "Older Notification",
            text = "This is a notification from a few days ago.",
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
            isGroupConversation = false,
            removeReason = "REASON_CLICK",
            timestamp = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000)
        )
    )

    NotinLogTheme {
        NotificationHistoryScreen(
            packageName = "com.example.app",
            appName = "Example App",
            notifications = mockNotifications,
            isExcluded = false,
            onToggleExclusion = {},
            onBack = {},
            deleteHistory = {}
        )
    }
}
