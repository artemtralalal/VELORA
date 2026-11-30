package com.fitglass.app.ui.onboarding

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.databinding.ActivityOnboardingBinding
import com.fitglass.app.ui.main.MainActivity
import com.fitglass.app.util.Notifications
import com.fitglass.app.util.ThemeHelper

class OnboardingActivity : AppCompatActivity() {
    private lateinit var b: ActivityOnboardingBinding
    private val app by lazy { application as FitGlassApp }
    private var step = 0

    private val notifPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        goMain()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this, app.prefs.theme)
        super.onCreate(savedInstanceState)
        if (app.prefs.onboarded) { goMain(); return }
        b = ActivityOnboardingBinding.inflate(layoutInflater)
        (b.root.parent as? android.view.ViewGroup)?.removeView(b.root); setContentView(b.root)

        b.inputAge.doAfterTextChanged {
            val age = it?.toString()?.toIntOrNull() ?: 18
            val minor = age < 18
            b.teenNote.visibility = if (minor) View.VISIBLE else View.GONE
            b.inputTarget.isEnabled = !minor
            b.inputTarget.alpha = if (minor) 0.5f else 1f
            if (minor) b.inputTarget.setText("")
        }

        b.btnNext.setOnClickListener {
            if (step == 0) {
                val name = b.inputName.text.toString().trim()
                if (name.isEmpty()) { toast(getString(R.string.fill_required)); return@setOnClickListener }
                animateStep(showSecond = true)
            } else {
                saveAndFinish()
            }
        }
    }

    private fun animateStep(showSecond: Boolean) {
        val out = if (showSecond) b.stepName else b.stepBody
        val inView = if (showSecond) b.stepBody else b.stepName
        out.animate().alpha(0f).translationX(-40f).setDuration(180).withEndAction {
            out.visibility = View.GONE
            out.alpha = 1f; out.translationX = 0f
            inView.alpha = 0f; inView.translationX = 40f; inView.visibility = View.VISIBLE
            inView.animate().alpha(1f).translationX(0f).setDuration(220).start()
        }.start()
        step = if (showSecond) 1 else 0
        b.stepIndicator.text = if (showSecond) "2 / 2" else "1 / 2"
        b.btnNext.text = getString(if (showSecond) R.string.start else R.string.next)
    }

    private fun saveAndFinish() {
        val name = b.inputName.text.toString().trim()
        val surname = b.inputSurname.text.toString().trim()
        val age = b.inputAge.text.toString().toIntOrNull()
        val height = b.inputHeight.text.toString().replace(',', '.').toFloatOrNull()
        val weight = b.inputWeight.text.toString().replace(',', '.').toFloatOrNull()
        val target = b.inputTarget.text.toString().replace(',', '.').toFloatOrNull()
        if (name.isEmpty() || age == null || height == null || weight == null) {
            toast(getString(R.string.fill_required)); return
        }
        val minor = age < 18
        app.prefs.name = name
        app.prefs.surname = surname
        app.prefs.age = age
        app.prefs.heightCm = height
        app.prefs.currentWeight = weight
        app.prefs.targetWeight = if (minor) weight else (target ?: weight)
        app.prefs.onboarded = true
        Notifications.ensureChannel(this)
        Notifications.scheduleDaily(this)

        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        goMain()
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
}
