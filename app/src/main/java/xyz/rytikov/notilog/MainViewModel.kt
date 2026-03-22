package xyz.rytikov.notilog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import xyz.rytikov.notilog.data.AppNotificationCount
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: DefaultNotinRepository
) : ViewModel() {

    val appNotificationCounts: StateFlow<List<AppNotificationCount>> = repository.getAppNotificationCounts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}
