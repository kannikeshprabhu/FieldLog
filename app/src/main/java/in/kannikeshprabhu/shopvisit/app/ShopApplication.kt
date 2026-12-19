package `in`.kannikeshprabhu.shopvisit.app

import android.app.Application

class ShopApplication: Application() {
    lateinit var appContainer: AppContainer
    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }
}