package xyz.rytikov.notilog

import org.junit.runner.RunWith
import org.junit.runners.Suite
import xyz.rytikov.notilog.data.NotificationDaoTest

@RunWith(Suite::class)
@Suite.SuiteClasses(
    NotificationDaoTest::class,
    MainActivityTest::class,
    ExcludedAppsActivityTest::class,
    HistoryActivityTest::class,
)
class AppTestSuite
