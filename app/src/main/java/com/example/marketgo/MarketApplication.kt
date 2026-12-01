package com.example.marketgo

import android.app.Application
import com.example.marketgo.data1.AppContainer
import com.example.marketgo.data1.DefaultAppContainer
import com.example.marketgo.work.NotificationHelper

class MarketApplication : Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        NotificationHelper.createChannel(this)
    }
}