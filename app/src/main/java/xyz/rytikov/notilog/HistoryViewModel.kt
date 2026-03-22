package xyz.rytikov.notilog

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.rytikov.notilog.data.NotificationExtras
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: DefaultNotinRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val packageName: String = savedStateHandle.get<String>(HistoryActivity.EXTRA_PACKAGE_NAME) ?: ""

    val notifications: StateFlow<List<NotificationExtras>> =
        repository.getNotificationsByPackage(packageName)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val isExcluded: StateFlow<Boolean> = repository.isAppExcluded(packageName)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun toggleExclusion() {
        viewModelScope.launch {
            if (isExcluded.value) {
                repository.includeApp(packageName)
            } else {
                repository.excludeApp(packageName)
            }
        }
    }

    fun deleteAppNotifications() {
        viewModelScope.launch {
            repository.deleteAppNotifications(packageName)
        }
    }
}
