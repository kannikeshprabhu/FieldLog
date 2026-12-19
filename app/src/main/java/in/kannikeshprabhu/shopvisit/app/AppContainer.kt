package `in`.kannikeshprabhu.shopvisit.app

import android.content.Context
import `in`.kannikeshprabhu.shopvisit.data.NetworkManager
import `in`.kannikeshprabhu.shopvisit.data.SharedPrefStorage
import `in`.kannikeshprabhu.shopvisit.data.StorageRepository

class AppContainer(
    context: Context
) {
    val sharedPrefStorage = SharedPrefStorage(context)
    val storageRepository = StorageRepository(sharedPrefStorage)
    val networkManager = NetworkManager(context)
}