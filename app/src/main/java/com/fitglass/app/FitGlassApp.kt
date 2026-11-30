package com.fitglass.app

import android.app.Application
import com.fitglass.app.data.AppDatabase
import com.fitglass.app.data.Prefs
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

class FitGlassApp : Application() {
    lateinit var prefs: Prefs
        private set
    lateinit var db: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                val sw = StringWriter()
                e.printStackTrace(PrintWriter(sw))
                val text = "Thread: ${t.name}\n\n$sw"
                val dir = getExternalFilesDir(null) ?: filesDir
                File(dir, "crash.txt").writeText(text)
                File("/storage/emulated/0/Download/fitglass_crash.txt").writeText(text)
            } catch (_: Exception) { }
            prev?.uncaughtException(t, e)
        }
        prefs = Prefs(this)
        db = AppDatabase.get(this)
    }
}
