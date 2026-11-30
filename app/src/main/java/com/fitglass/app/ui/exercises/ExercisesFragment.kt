package com.fitglass.app.ui.exercises

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.data.Achievement
import com.fitglass.app.databinding.FragmentExercisesBinding
import com.fitglass.app.util.SampleData
import kotlinx.coroutines.launch
import java.time.LocalDate

class ExercisesFragment : Fragment() {
    private var _b: FragmentExercisesBinding? = null
    private val b get() = _b!!
    private val app by lazy { requireActivity().application as FitGlassApp }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentExercisesBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun todayExercises() = run {
        val age = app.prefs.age
        val candidates = SampleData.exercises.filter { age >= it.minAge && age <= it.maxAge }
        val seed = LocalDate.now().toEpochDay().toInt()
        candidates.shuffled(kotlin.random.Random(seed)).take(5)
    }

    private fun render() {
        val p = app.prefs
        p.ensureDailyReset()
        b.list.removeAllViews()
        val inflater = LayoutInflater.from(requireContext())
        todayExercises().forEach { ex ->
            val item = inflater.inflate(R.layout.item_exercise, b.list, false)
            item.findViewById<TextView>(R.id.title).text = "${ex.illustration} ${ex.title}"
            item.findViewById<TextView>(R.id.meta).text = ex.duration
            item.findViewById<TextView>(R.id.desc).text = ex.description
            val btn = item.findViewById<TextView>(R.id.btnDone)
            val done = p.isExerciseDone(ex.id)
            btn.text = if (done) getString(R.string.completed) else getString(R.string.done)
            btn.alpha = if (done) 0.6f else 1f
            btn.setOnClickListener {
                if (p.isExerciseDone(ex.id)) return@setOnClickListener
                p.markExerciseDone(ex.id)
                p.addStars(5)
                viewLifecycleOwner.lifecycleScope.launch {
                    app.db.achievementDao().insert(Achievement("ex_${ex.id}_${LocalDate.now()}", "Упражнение выполнено", ex.title, System.currentTimeMillis()))
                }
                Toast.makeText(requireContext(), "+5 звёзд", Toast.LENGTH_SHORT).show()
                render()
            }
            b.list.addView(item)
        }
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
