package com.fitglass.app.ui.settings

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.fitglass.app.BuildConfig
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.databinding.FragmentSettingsBinding
import com.fitglass.app.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {
    private var _b: FragmentSettingsBinding? = null
    private val b get() = _b!!
    private val app by lazy { requireActivity().application as FitGlassApp }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentSettingsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        render()
        b.btnEditProfile.setOnClickListener { editProfile() }
        b.btnAvatar.setOnClickListener { pickAvatar() }
        b.themeOrange.setOnClickListener { setTheme("orange") }
        b.themeDarkOrange.setOnClickListener { setTheme("dark_orange") }
        b.themeLight.setOnClickListener { setTheme("light") }
        b.themeDark.setOnClickListener { setTheme("dark") }

        b.swNotif.setOnCheckedChangeListener { _, checked -> app.prefs.notificationsEnabled = checked }
        b.swSounds.setOnCheckedChangeListener { _, checked -> app.prefs.soundsEnabled = checked }
        b.swAnim.setOnCheckedChangeListener { _, checked -> app.prefs.animationsEnabled = checked }

        b.btnBgSettings.setOnClickListener {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + requireContext().packageName))
            startActivity(intent)
        }
        b.btnUpdateHistory.setOnClickListener { startActivity(Intent(requireContext(), UpdateHistoryActivity::class.java)) }
        b.btnReset.setOnClickListener { confirmReset() }
    }

    private fun render() {
        val p = app.prefs
        b.profileInfo.text = "${p.avatarEmoji} ${p.name} ${p.surname}\nВозраст: ${p.age}, рост: ${p.heightCm} см, вес: ${p.currentWeight} кг"
        b.swNotif.isChecked = p.notificationsEnabled
        b.swSounds.isChecked = p.soundsEnabled
        b.swAnim.isChecked = p.animationsEnabled
        b.aboutText.text = "${getString(R.string.about_app)}: FitGlass\n${getString(R.string.app_version)}: ${BuildConfig.VERSION_NAME}\nLiquid Glass / iOS 26 inspired UI"
    }

    private fun setTheme(theme: String) {
        if (app.prefs.theme == theme) return
        app.prefs.theme = theme
        requireActivity().recreate()
    }

    private fun editProfile() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 24, 48, 0) }
        val name = EditText(ctx).apply { hint = "Имя"; setText(app.prefs.name) }
        val surname = EditText(ctx).apply { hint = "Фамилия"; setText(app.prefs.surname) }
        val age = EditText(ctx).apply { hint = "Возраст"; inputType = android.text.InputType.TYPE_CLASS_NUMBER; setText(app.prefs.age.toString()) }
        val height = EditText(ctx).apply { hint = "Рост"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(app.prefs.heightCm.toString()) }
        val weight = EditText(ctx).apply { hint = "Вес"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(app.prefs.currentWeight.toString()) }
        layout.addView(name); layout.addView(surname); layout.addView(age); layout.addView(height); layout.addView(weight)
        AlertDialog.Builder(ctx).setTitle(R.string.edit_profile).setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                app.prefs.name = name.text.toString().trim().ifBlank { app.prefs.name }
                app.prefs.surname = surname.text.toString().trim()
                app.prefs.age = age.text.toString().toIntOrNull() ?: app.prefs.age
                app.prefs.heightCm = height.text.toString().replace(',', '.').toFloatOrNull() ?: app.prefs.heightCm
                app.prefs.currentWeight = weight.text.toString().replace(',', '.').toFloatOrNull() ?: app.prefs.currentWeight
                if (app.prefs.isMinor()) app.prefs.targetWeight = app.prefs.currentWeight
                render()
            }.setNegativeButton(R.string.cancel, null).show()
    }

    private fun pickAvatar() {
        val avatars = arrayOf("🙂", "😎", "⭐", "🔥", "💪", "🌿", "🦊", "🐱")
        AlertDialog.Builder(requireContext()).setTitle(R.string.choose_avatar)
            .setItems(avatars) { _, which -> app.prefs.avatarEmoji = avatars[which]; render() }
            .show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(requireContext()).setTitle(R.string.reset_data).setMessage(R.string.reset_confirm)
            .setPositiveButton(R.string.reset_data) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    app.db.weightDao().clear()
                    app.db.achievementDao().clear()
                    app.db.rewardDao().clear()
                    app.prefs.clearAll()
                    Toast.makeText(requireContext(), R.string.reset_done, Toast.LENGTH_SHORT).show()
                    val i = Intent(requireContext(), OnboardingActivity::class.java)
                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(i)
                }
            }.setNegativeButton(R.string.cancel, null).show()
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
