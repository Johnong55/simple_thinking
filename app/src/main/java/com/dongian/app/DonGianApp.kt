package com.dongian.app

import android.app.Application
import com.dongian.app.di.AppContainer

class DonGianApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
