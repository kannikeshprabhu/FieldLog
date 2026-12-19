package `in`.kannikeshprabhu.shopvisit.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import `in`.kannikeshprabhu.shopvisit.app.ShopApplication
import `in`.kannikeshprabhu.shopvisit.data.StorageRepository
import `in`.kannikeshprabhu.shopvisit.model.SyncStatus
import `in`.kannikeshprabhu.shopvisit.model.Visit
import java.util.UUID

class VisitsViewmodel(
    private val repository: StorageRepository
): ViewModel() {
    val visits = repository.visits
    init {
        repository.loadVisits()
    }

    fun saveVisits(shop: String, outcome: String, note: String, isOnline: Boolean) {
        Visit(
            UUID.randomUUID().toString(),
            shop,
            outcome,
            note,
            System.currentTimeMillis(),
            if (isOnline) SyncStatus.SYNCED else SyncStatus.PENDING
        ).let(repository::addVisit)
    }

    fun markAsSynced(id: String, isOnline: Boolean) {
        if (isOnline) repository.markVisitAsSynced(id)
    }

    companion object {
        fun factory(application: ShopApplication): ViewModelProvider.Factory {
            return viewModelFactory {
                initializer {
                    VisitsViewmodel(
                        application.appContainer.storageRepository
                    )
                }
            }
        }
    }
}