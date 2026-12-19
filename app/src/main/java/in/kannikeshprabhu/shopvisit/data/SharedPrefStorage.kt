package `in`.kannikeshprabhu.shopvisit.data

import android.content.Context
import androidx.core.content.edit

class SharedPrefStorage(context: Context) {
    companion object {
        private val PREF_NAME = "shop_visit"
    }

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun save(key: String, value: String) {
        prefs.edit { putString(key, value) }
    }

    fun getString(key: String, default: String): String? {
        return prefs.getString(key, default)
    }

    fun clearAll() {
        prefs.edit {
            clear()
        }
    }
}