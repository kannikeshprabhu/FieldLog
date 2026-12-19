package `in`.kannikeshprabhu.shopvisit.model

import org.json.JSONArray
import org.json.JSONObject

data class Visit(
    val id: String,
    val shopName: String,
    val outcome: String,
    val note: String,
    val visitedAt: Long,
    val syncStatus: SyncStatus
)

fun List<Visit>.toJsonArray(): JSONArray {
    val array = JSONArray()

    forEach { visit ->
        array.put(
            JSONObject()
                .put("id", visit.id)
                .put("shopName", visit.shopName)
                .put("outcome", visit.outcome)
                .put("note", visit.note)
                .put("visitedAt", visit.visitedAt)
                .put("syncStatus", visit.syncStatus.name)
        )
    }

    return array
}

fun fromJsonArrayToVisits(value: String?): List<Visit> {
    if (value.isNullOrBlank() || value.length < 2) return emptyList()
    val array = JSONArray(value)

    return (0 until array.length()).map { index ->
        val item = array.getJSONObject(index)

        Visit(
            id = item.getString("id"),
            shopName = item.getString("shopName"),
            outcome = item.getString("outcome"),
            note = item.getString("note"),
            visitedAt = item.getLong("visitedAt"),
            syncStatus = SyncStatus.valueOf(item.optString("syncStatus", "PENDING"))
        )
    }
}