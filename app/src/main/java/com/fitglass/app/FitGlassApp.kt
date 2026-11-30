package com.fitglass.app

import android.app.Application
import com.fitglass.app.data.AppDatabase
import com.fitglass.app.data.Prefs

class FitGlassApp : Application() {
    lateinit var prefs: Prefs
        private set
    lateinit var db: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        db = AppDatabase.get(this)
    }
}
