package com.fitglass.app.ui.graph

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.data.WeightEntry
import com.fitglass.app.databinding.FragmentGraphBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class GraphFragment : Fragment() {
    private var _b: FragmentGraphBinding? = null
    private val b get() = _b!!
    private val app by lazy { requireActivity().application as FitGlassApp }
    private var all: List<WeightEntry> = emptyList()
    private var filter = "all"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentGraphBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        b.filterWeek.setOnClickListener { filter = "week"; render() }
        b.filterMonth.setOnClickListener { filter = "month"; render() }
        b.filterAll.setOnClickListener { filter = "all"; render() }
        b.fabAdd.setOnClickListener { showAddDialog() }

        app.db.weightDao().observeAll().observe(viewLifecycleOwner) {
            all = it
            render()
        }
    }

    private fun render() {
        val now = System.currentTimeMillis()
        val filtered = when (filter) {
            "week" -> all.filter { now - it.timestamp <= 7L * 24 * 3600 * 1000 }
            "month" -> all.filter { now - it.timestamp <= 30L * 24 * 3600 * 1000 }
            else -> all
        }
        b.chart.setEntries(filtered)
        b.emptyText.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        val fmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("ru"))
        val items = filtered.sortedByDescending { it.timestamp }.map { "${fmt.format(Date(it.timestamp))} — ${it.weightKg} кг" }
        b.list.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, items).also { ad ->
            // make text white-ish
        }
        b.list.adapter = object : ArrayAdapter<String>(requireContext(), android.R.layout.simple_list_item_1, items) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as android.widget.TextView
                v.setTextColor(0xEEFFFFFF.toInt())
                v.textSize = 14f
                return v
            }
        }
    }

    private fun showAddDialog() {
        val ctx = requireContext()
        val layout = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL; setPadding(48, 24, 48, 0)
        }
        val dateInput = EditText(ctx).apply { hint = "Дата и время"; setText(SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())) }
        val weightInput = EditText(ctx).apply { hint = getString(R.string.weight_kg); inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL; setText(app.prefs.currentWeight.toString()) }
        layout.addView(dateInput); layout.addView(weightInput)
        AlertDialog.Builder(ctx).setTitle(R.string.add_record).setView(layout)
            .setPositiveButton(R.string.save) { _, _ ->
                val w = weightInput.text.toString().replace(',', '.').toFloatOrNull()
                if (w == null) { Toast.makeText(ctx, R.string.fill_required, Toast.LENGTH_SHORT).show(); return@setPositiveButton }
                val ts = try { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).parse(dateInput.text.toString())?.time ?: System.currentTimeMillis() } catch (_: Exception) { System.currentTimeMillis() }
                viewLifecycleOwner.lifecycleScope.launch {
                    app.db.weightDao().insert(WeightEntry(timestamp = ts, weightKg = w))
                    app.prefs.currentWeight = w
                    Toast.makeText(ctx, R.string.record_saved, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
