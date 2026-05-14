package com.ksheerasagara.app

import android.app.Application
import com.ksheerasagara.app.data.AppContainer

class KsheeraSagaraApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
