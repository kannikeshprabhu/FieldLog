package `in`.kannikeshprabhu.shopvisit.data

import `in`.kannikeshprabhu.shopvisit.model.SyncStatus
import `in`.kannikeshprabhu.shopvisit.model.Visit
import `in`.kannikeshprabhu.shopvisit.model.fromJsonArrayToVisits
import `in`.kannikeshprabhu.shopvisit.model.toJsonArray
import `in`.kannikeshprabhu.shopvisit.utils.LogUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class StorageRepository(
    private val prefsStorage: SharedPrefStorage
) {
    companion object {
        private const val VISITS_KEY = "shop_visits_key"
    }

    private val _visits = MutableStateFlow<List<Visit>>(emptyList())
    val visits = _visits.asStateFlow()

    fun loadVisits() {
        try {
            val visits = fromJsonArrayToVisits(prefsStorage.getString(VISITS_KEY, "[]"))
            _visits.value = visits
        } catch (e: Exception) {
            LogUtil.logException(e)
        }
    }

    fun saveVisits() {
        try {
            prefsStorage.save(VISITS_KEY, visits.value.toJsonArray().toString())
        } catch (e: Exception) {
            LogUtil.logException(e)
        }
    }

    fun addVisit(visit: Visit) {
        _visits.value = listOf(visit) + _visits.value
        saveVisits()
    }

    fun markVisitAsSynced(id: String) {
        val visits = _visits.value
        val visit = visits.firstOrNull { visit -> visit.id == id }
            ?.copy(syncStatus = SyncStatus.SYNCED)
            ?: return

        val updateVisitList = visits.map { prevVisits ->
            if (prevVisits.id == id) return@map visit
            prevVisits
        }

        _visits.value = updateVisitList
        saveVisits()
    }
}