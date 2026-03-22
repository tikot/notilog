package xyz.rytikov.notilog.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import xyz.rytikov.notilog.data.ExcludedApp
import xyz.rytikov.notilog.data.NotificationDao
import xyz.rytikov.notilog.data.NotificationExtras

class DefaultNotinRepositoryTest {

    private lateinit var repository: DefaultNotinRepository
    private val notificationDao: NotificationDao = mock()

    @Before
    fun setup() = runTest {
        repository = DefaultNotinRepository(notificationDao)
    }

    @Test
    fun `insertNotification when app is excluded show not insert`() = runTest {
        val packageName = "verify.excluded.app"
        val notification = mock<NotificationExtras> {
            on { this.packageName } doReturn packageName
        }
        whenever(notificationDao.isAppExcludedNonFlow(packageName))
            .thenReturn(true)

        repository.insertNotification(notification)

        verify(notificationDao, never())
            .insertNotification(any())
    }

    @Test
    fun `insertNotification when app is not excluded should insert`() = runTest {
        val packageName = "verify.included.app"
        val notification = mock<NotificationExtras> {
            on { this.packageName } doReturn packageName
        }

        whenever(notificationDao.getNotificationsOlderThanNonFlow(any()))
            .thenReturn(emptyList())
        whenever(notificationDao.isAppExcludedNonFlow(packageName))
            .thenReturn(false)

        repository.insertNotification(notification)

        verify(notificationDao).insertNotification(notification)
    }

    @Test
    fun `excludeApp should call dao`() = runTest {
        val packageName = "verify.example.app"
        repository.excludeApp(packageName)
        verify(notificationDao).excludeApp(ExcludedApp(packageName))
    }

    @Test
    fun `includeApp should call dao`() = runTest {
        val packageName = "verify.example.app"
        repository.includeApp(packageName)
        verify(notificationDao).includeApp(ExcludedApp(packageName))
    }
}
