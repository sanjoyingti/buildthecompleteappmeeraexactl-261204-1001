package com.aibuilt.buildthecompleteappmeeraexactl

import android.app.Application
import com.aibuilt.buildthecompleteappmeeraexactl.data.AppContainer

class MeeraApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: MeeraApp
            private set

        @Volatile
        var container: AppContainer? = null
    }
}
