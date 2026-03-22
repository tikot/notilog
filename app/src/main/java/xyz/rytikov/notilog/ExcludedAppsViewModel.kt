package xyz.rytikov.notilog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.rytikov.notilog.data.ExcludedApp
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository
import javax.inject.Inject

@HiltViewModel
class ExcludedAppsViewModel @Inject constructor(
    private val repository: DefaultNotinRepository
) : ViewModel() {

    val excludedApps: StateFlow<List<ExcludedApp>> = repository.getExcludedApps()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addExcludedApp(packageName: String) {
        if (packageName.isBlank()) return
        viewModelScope.launch {
            repository.excludeApp(packageName)
        }
    }

    fun removeExcludedApp(packageName: String) {
        viewModelScope.launch {
            repository.includeApp(packageName)
        }
    }
}
