package io.github.prateekthakur272.tagyard

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import io.github.prateekthakur272.tagyard.service.work.UpdateCheckWorker

@HiltAndroidApp
class TagyardApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        UpdateCheckWorker.schedule(this)
    }
}
