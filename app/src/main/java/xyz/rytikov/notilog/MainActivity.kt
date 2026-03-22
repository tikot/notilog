package xyz.rytikov.notilog

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dagger.hilt.android.AndroidEntryPoint
import xyz.rytikov.notilog.data.AppNotificationCount
import xyz.rytikov.notilog.ui.theme.NotinLogTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotinLogTheme {
                val appCounts by viewModel.appNotificationCounts.collectAsState()
                StartHere(appCounts)
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartHere(appCounts: List<AppNotificationCount>) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState()
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                actions = {
                    IconButton(onClick = {
                        context.startActivity(
                            Intent(
                                context,
                                ExcludedAppsActivity::class.java
                            )
                        )
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.settings_icon_description)
                        )
                    }
                    InfoBox {
                    }
                }, colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.background,
                    navigationIconContentColor = MaterialTheme.colorScheme.background
                ), title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }, scrollBehavior = scrollBehavior
            )
        }) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            Box(modifier = Modifier.padding(5.dp, 0.dp, 5.dp, 0.dp)) {
                OnOffPermissionCheck()
            }
            StartContent(appCounts)
        }
    }
}

fun canViewPostNotification(context: Context): Boolean {
    val listeners: String? = Settings.Secure.getString(
        context.contentResolver,
        "enabled_notification_listeners"
    )
    return listeners?.contains(context.packageName) == true
}

@Composable
fun OnOffPermissionCheck() {
    val context: Context = LocalContext.current.applicationContext

    var on by remember { mutableStateOf(canViewPostNotification(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        on = canViewPostNotification(context)
    }
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
            )
            .padding(20.dp, 6.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterVertically)
        ) {
            Text(
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                text = if (on) {
                    stringResource(R.string.allowed_notification)
                } else {
                    stringResource(R.string.no_notification_access)
                },
            )
            if (!on) {
                Text(
                    style = MaterialTheme.typography.bodyMedium,
                    text = stringResource(R.string.enabled_post_notifications_permission)
                )
            }
        }

        TextButton(onClick = {
            context.startActivity(
                Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                    /**
                     * Ignoring the history stack, personally don't like how it stacks in
                     * app activity history it should be a different app in recently used apps.
                     * Sure your argument might be correct but when looking that recently used apps
                     * it not clear what app have open. It opens the Intent even if it is a
                     * different system/app activity.
                     */
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }) {
            if (canViewPostNotification(context)) {
                Text(text = stringResource(R.string.turn_off))
            } else {
                Text(text = stringResource(R.string.turn_on))
            }

        }
    }
}

@Composable
fun StartContent(appCounts: List<AppNotificationCount>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(appCounts) { appCount ->
            LogAppItem(appCount)
        }
    }
}

@Composable
fun LogAppItem(appCount: AppNotificationCount) {
    val context = LocalContext.current
    val icon = remember(appCount.packageName) {
        runCatching {
            context.packageManager.getApplicationIcon(appCount.packageName)
        }.getOrNull()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val intent = Intent(
                    context,
                    HistoryActivity::class.java
                ).apply {
                    putExtra(HistoryActivity.EXTRA_PACKAGE_NAME, appCount.packageName)
                    putExtra(HistoryActivity.EXTRA_APP_NAME, appCount.appName)
                }
                context.startActivity(intent)
            }
            .padding(5.dp, 7.dp, 5.dp, 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Image(
                bitmap = icon.toBitmap().asImageBitmap(),
                contentDescription = stringResource(R.string.app_icon_description),
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background),
                contentDescription = stringResource(R.string.app_icon_description),
                modifier = Modifier.size(48.dp),
                contentScale = ContentScale.Fit
            )
        }
        Column(modifier = Modifier.padding(start = 16.dp)) {
            appCount.appName?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = appCount.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.notifications_count, appCount.count),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun InfoBox(runAction: () -> Unit) {
    val openInfoDialog = remember { mutableStateOf(false) }
    IconButton(onClick = {
        openInfoDialog.value = !openInfoDialog.value
    }) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = stringResource(R.string.info_icon_description)
        )
    }

    if (openInfoDialog.value) {
        Dialog(onDismissRequest = {
            openInfoDialog.value = false
        }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.project_info_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            modifier = Modifier.padding(0.dp, 8.dp),
                            text = stringResource(R.string.project_info)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(
                            onClick = { openInfoDialog.value = false },
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Text(stringResource(R.string.dismiss))
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun StartHerePreview() {
    NotinLogTheme {
        StartHere(
            appCounts = listOf(
                AppNotificationCount("example.app", "Example App", 10),
                AppNotificationCount("com.google.android.gm", "Gmail", 5),
                AppNotificationCount("com.android.settings", "Settings", 2),
                AppNotificationCount("xyz.rytikov.notilog", "Noti.log", 1)
            )
        )
    }
}
