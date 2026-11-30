package com.fitglass.app.ui.settings

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.fitglass.app.FitGlassApp
import com.fitglass.app.R
import com.fitglass.app.util.SampleData
import com.fitglass.app.util.ThemeHelper

class UpdateHistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val app = application as FitGlassApp
        ThemeHelper.apply(this, app.prefs.theme)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_history)
        val list = findViewById<LinearLayout>(R.id.list)
        SampleData.updateHistory.forEach { (ver, text) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundResource(R.drawable.glass_card)
                val p = (16 * resources.displayMetrics.density).toInt()
                setPadding(p, p, p, p)
                val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                lp.bottomMargin = (12 * resources.displayMetrics.density).toInt()
                layoutParams = lp
            }
            val t1 = TextView(this).apply { this.text = "Версия $ver"; setTextColor(0xFFFFFFFF.toInt()); textSize = 18f; setTypeface(typeface, android.graphics.Typeface.BOLD) }
            val t2 = TextView(this).apply { this.text = text; setTextColor(0xCCFFFFFF.toInt()); textSize = 14f }
            card.addView(t1); card.addView(t2)
            list.addView(card)
        }
    }
}
