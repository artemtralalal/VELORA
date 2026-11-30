package com.fitglass.app.ui.rewards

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
import com.fitglass.app.data.RewardOwned
import com.fitglass.app.databinding.FragmentRewardsBinding
import com.fitglass.app.util.SampleData
import kotlinx.coroutines.launch

class RewardsFragment : Fragment() {
    private var _b: FragmentRewardsBinding? = null
    private val b get() = _b!!
    private val app by lazy { requireActivity().application as FitGlassApp }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _b = FragmentRewardsBinding.inflate(inflater, container, false)
        return b.root
    }

    override fun onResume() { super.onResume(); render() }

    private fun render() {
        b.stars.text = getString(R.string.stars_count, app.prefs.stars)
        app.db.rewardDao().observeAll().observe(viewLifecycleOwner) { owned ->
            val ownedIds = owned.map { it.rewardId }.toSet()
            b.list.removeAllViews()
            val inf = LayoutInflater.from(requireContext())
            SampleData.rewards.forEach { r ->
                val item = inf.inflate(R.layout.item_reward, b.list, false)
                item.findViewById<TextView>(R.id.emoji).text = r.emoji
                item.findViewById<TextView>(R.id.title).text = r.title
                item.findViewById<TextView>(R.id.desc).text = "${r.description} · ${r.cost}★"
                val btn = item.findViewById<TextView>(R.id.btn)
                val isOwned = ownedIds.contains(r.id)
                btn.text = if (isOwned) getString(R.string.owned) else getString(R.string.buy)
                btn.alpha = if (isOwned) 0.6f else 1f
                btn.setOnClickListener {
                    if (isOwned) return@setOnClickListener
                    if (app.prefs.stars < r.cost) {
                        Toast.makeText(requireContext(), R.string.not_enough_stars, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    app.prefs.stars = app.prefs.stars - r.cost
                    viewLifecycleOwner.lifecycleScope.launch {
                        app.db.rewardDao().insert(RewardOwned(r.id, System.currentTimeMillis()))
                    }
                    Toast.makeText(requireContext(), "Награда получена!", Toast.LENGTH_SHORT).show()
                    render()
                }
                b.list.addView(item)
            }
        }
    }

    override fun onDestroyView() { _b = null; super.onDestroyView() }
}
