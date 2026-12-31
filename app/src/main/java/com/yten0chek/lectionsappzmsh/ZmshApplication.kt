package com.yten0chek.lectionsappzmsh

import android.app.Application
import com.yten0chek.lectionsappzmsh.core.di.networkModule
import com.yten0chek.lectionsappzmsh.feature.schedule.di.scheduleModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ZmshApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@ZmshApplication)

            modules(
                networkModule,
                scheduleModule
            )
        }
    }
}