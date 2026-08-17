package com.phonk

import android.app.Application

class PhonkApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.application = this
    }
}
