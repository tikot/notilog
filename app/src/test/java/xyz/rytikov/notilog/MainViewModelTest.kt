package xyz.rytikov.notilog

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
import org.mockito.kotlin.whenever
import xyz.rytikov.notilog.data.AppNotificationCount
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val repository: DefaultNotinRepository = mock()
    private lateinit var viewModel: MainViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `appNotificationCounts should emit values from repository`() = runTest {
        val counts = listOf(
            AppNotificationCount("pkg1", "App 1", 5),
            AppNotificationCount("pkg2", "App 2", 10)
        )
        whenever(repository.getAppNotificationCounts()).thenReturn(flowOf(counts))

        viewModel = MainViewModel(repository)

        viewModel.appNotificationCounts.test {
            assertEquals(counts, awaitItem())
        }
    }
}
