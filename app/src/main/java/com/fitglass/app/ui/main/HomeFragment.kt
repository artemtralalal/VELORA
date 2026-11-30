package com.fitglass.app.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.databinding.FragmentHomeBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HomeFragment : Fragment() {
    private var _b: FragmentHomeBinding? = null
    private val b get() = _b!!
    private val app by lazy { requireActivity().application as FitGlassApp }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentHomeBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        app.db.achievementDao().observeRecent().observe(viewLifecycleOwner) { list ->
            _b?.achievementsText?.text = if (list.isEmpty()) "Пока нет достижений — выполните первое упражнение!"
            else list.take(3).joinToString("\n") { "• ${it.title} — ${it.description}" }
        }
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val p = app.prefs
        p.ensureDailyReset()
        b.greeting.text = getString(R.string.greeting, p.name.ifBlank { "друг" })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru")))
        b.dateText.text = date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
        b.starsText.text = getString(R.string.stars_count, p.stars)
        b.goalText.text = if (p.isMinor()) getString(R.string.safe_goal) else "Цель: ${p.targetWeight} кг · сейчас ${p.currentWeight} кг"

        val done = p.dailyExerciseDone.split(',').filter { it.isNotBlank() }.size
        val progress = (done * 100 / 5).coerceIn(0, 100)
        b.progressBar.progress = progress
        b.progressText.text = "Сегодня выполнено: $done из 5 упражнений"
        b.activitySummary.text = "Шаги к хорошему самочувствию каждый день. Продолжайте в своём темпе."
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
