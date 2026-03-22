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
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import xyz.rytikov.notilog.data.ExcludedApp
import xyz.rytikov.notilog.data.repository.DefaultNotinRepository

@OptIn(ExperimentalCoroutinesApi::class)
class ExcludedAppsViewModelTest {

    private val repository: DefaultNotinRepository = mock()
    private lateinit var viewModel: ExcludedAppsViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        whenever(repository.getExcludedApps()).thenReturn(flowOf(emptyList()))
        viewModel = ExcludedAppsViewModel(repository)

    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `excludedApps should emit values from repository`() = runTest {
        val excludedApps = listOf(
            ExcludedApp("pkg1"),
            ExcludedApp("pkg2")
        )
        whenever(repository.getExcludedApps()).thenReturn(flowOf(excludedApps))
        viewModel = ExcludedAppsViewModel(repository)

        viewModel.excludedApps.test {
            assertEquals(excludedApps, awaitItem())
        }
    }

    @Test
    fun `addExcludedApp should call repository`() = runTest {
        val packageName = "verify.example.new"
        viewModel.addExcludedApp(packageName)
        verify(repository).excludeApp(packageName)
    }

    @Test
    fun `removeExcludedApp should call repository`() = runTest {
        val packageName = "verify.example.old"
        viewModel.removeExcludedApp(packageName)
        verify(repository).includeApp(packageName)
    }
}
