package `in`.kannikeshprabhu.shopvisit

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import `in`.kannikeshprabhu.shopvisit.data.SharedPrefStorage
import `in`.kannikeshprabhu.shopvisit.data.StorageRepository
import `in`.kannikeshprabhu.shopvisit.model.SyncStatus
import `in`.kannikeshprabhu.shopvisit.model.Visit

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class StorageRepositoryTest {
    private lateinit var repository: StorageRepository
    private lateinit var storage: SharedPrefStorage

    @Before
    fun setUp() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        storage = SharedPrefStorage(context)
        storage.clearAll()

        repository = StorageRepository(storage)
    }

    @Test
    fun addVisit_savesVisitToRepository() {
        val visit = sampleVisit()

        repository.addVisit(visit)

        assertEquals(listOf(visit), repository.visits.value)
    }

    @Test
    fun loadVisits_restoresSavedVisit() {
        val visit = sampleVisit()
        repository.addVisit(visit)

        val reopenedRepository = StorageRepository(storage)
        reopenedRepository.loadVisits()

        assertEquals(listOf(visit), repository.visits.value)
    }

    @Test
    fun markVisitAsSynced_changesStatusAndPersistsIt() {
        val visit = sampleVisit()
        repository.addVisit(visit)

        repository.markVisitAsSynced(visit.id)

        assertEquals(SyncStatus.SYNCED, repository.visits.value.first().syncStatus)

        val reopenedRepository = StorageRepository(storage)
        reopenedRepository.loadVisits()

        assertEquals(SyncStatus.SYNCED, repository.visits.value.first().syncStatus)
    }

    private fun sampleVisit(): Visit {
        return Visit(
            id = "test-visit-1",
            shopName = "Corner Shop",
            outcome = "Visited",
            note = "Owner was available",
            visitedAt = 1_700_000_000_000L,
            syncStatus = SyncStatus.PENDING
        )
    }
}