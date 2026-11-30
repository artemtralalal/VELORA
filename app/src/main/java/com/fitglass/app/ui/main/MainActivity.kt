package com.fitglass.app.ui.main

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.fitglass.app.BuildConfig
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.databinding.ActivityMainBinding
import com.fitglass.app.ui.exercises.ExercisesFragment
import com.fitglass.app.ui.graph.GraphFragment
import com.fitglass.app.ui.rewards.RewardsFragment
import com.fitglass.app.ui.settings.SettingsFragment
import com.fitglass.app.util.ThemeHelper
import com.fitglass.app.widget.LiquidBottomNav

class MainActivity : AppCompatActivity() {
    lateinit var b: ActivityMainBinding
    val app by lazy { application as FitGlassApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this, app.prefs.theme)
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        (b.root.parent as? android.view.ViewGroup)?.removeView(b.root); setContentView(b.root)

        b.pager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 5
            override fun createFragment(position: Int): Fragment = when (position) {
                0 -> HomeFragment()
                1 -> GraphFragment()
                2 -> ExercisesFragment()
                3 -> RewardsFragment()
                else -> SettingsFragment()
            }
        }
        b.pager.offscreenPageLimit = 4

        b.bottomNav.onTabSelected = object : LiquidBottomNav.OnTabSelected {
            override fun onTabSelected(index: Int, fromUser: Boolean) {
                if (b.pager.currentItem != index) b.pager.setCurrentItem(index, app.prefs.animationsEnabled)
            }
        }
        b.pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                b.bottomNav.setSelected(position, animate = app.prefs.animationsEnabled, fromUser = false)
            }
        })

        maybeShowUpdateBanner()
    }

    private fun maybeShowUpdateBanner() {
        val v = BuildConfig.VERSION_NAME
        if (app.prefs.lastSeenVersion != v) {
            b.updateVersion.text = getString(R.string.version_format, v)
            b.updateBanner.visibility = View.VISIBLE
            b.updateBanner.alpha = 0f
            b.updateBanner.translationY = -40f
            b.updateBanner.animate().alpha(1f).translationY(0f).setDuration(350).start()
            b.updateClose.setOnClickListener {
                b.updateBanner.animate().alpha(0f).translationY(-40f).setDuration(250).withEndAction {
                    b.updateBanner.visibility = View.GONE
                }.start()
                app.prefs.lastSeenVersion = v
            }
        } else {
            b.updateBanner.visibility = View.GONE
        }
    }
}
