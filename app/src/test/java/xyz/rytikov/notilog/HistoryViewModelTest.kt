package xyz.rytikov.notilog

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import xyz.rytikov.notilog.data.NotificationExtras
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val repository: DefaultNotinRepository = mock()
    private lateinit var viewModel: HistoryViewModel
    private val testDispatcher = UnconfinedTestDispatcher()
    private val packageName = "verify.example.app"

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        whenever(repository.getNotificationsByPackage(packageName))
            .thenReturn(flowOf(emptyList()))
        whenever(repository.isAppExcluded(packageName))
            .thenReturn(flowOf(false))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HistoryViewModel {
        val savedStateHandle = SavedStateHandle(
            mapOf(HistoryActivity.EXTRA_PACKAGE_NAME to packageName)
        )
        return HistoryViewModel(repository, savedStateHandle)
    }

    @Test
    fun `notifications should emit values from repository`() = runTest {
        val notifications = listOf(
            mock<NotificationExtras>(),
            mock<NotificationExtras>()
        )
        whenever(repository.getNotificationsByPackage(packageName))
            .thenReturn(flowOf(notifications))
        
        viewModel = createViewModel()

        viewModel.notifications.test {
            assertEquals(notifications, awaitItem())
        }
    }

    @Test
    fun `toggleExclusion should call excludeApp when not excluded`() = runTest {
        whenever(repository.isAppExcluded(packageName))
            .thenReturn(flowOf(false))
        viewModel = createViewModel()

        viewModel.isExcluded.test {
            assertEquals(false, awaitItem())
            viewModel.toggleExclusion()
            verify(repository).excludeApp(packageName)
        }
    }

    @Test
    fun `toggleExclusion should call includeApp when already excluded`() = runTest {
        whenever(repository.isAppExcluded(packageName))
            .thenReturn(flowOf(true))
        viewModel = createViewModel()

        viewModel.isExcluded.test {
            assertEquals(true, awaitItem())
            viewModel.toggleExclusion()
            verify(repository).includeApp(packageName)
        }
    }

    @Test
    fun `deleteAppNotifications should call repository`() = runTest {
        viewModel = createViewModel()
        viewModel.deleteAppNotifications()
        verify(repository).deleteAppNotifications(packageName)
    }
}
