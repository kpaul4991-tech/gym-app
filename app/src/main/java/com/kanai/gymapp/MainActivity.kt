package com.kanai.gymapp

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var progress: Progress
    private lateinit var root: LinearLayout
    private val today = Plan.today()
    private var viewDay = Plan.today()
    private val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val bg = Color.parseColor("#101410")
    private val green = Color.parseColor("#2E9E4F")
    private val card = Color.parseColor("#1C231C")
    private val grey = Color.parseColor("#8A948A")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(bg)
        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(dp(16), dp(40), dp(16), dp(24))
        scroll.addView(root)
        setContentView(scroll)
        render()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(s: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView {
        val t = TextView(this)
        t.text = s
        t.textSize = size
        t.setTextColor(color)
        if (bold) t.setTypeface(null, Typeface.BOLD)
        return t
    }

    private fun button(label: String, filled: Boolean, onClick: () -> Unit): Button {
        val b = Button(this)
        b.text = label
        b.setTextColor(Color.WHITE)
        b.isAllCaps = false
        val shape = GradientDrawable()
        shape.cornerRadius = dp(12).toFloat()
        shape.setColor(if (filled) green else card)
        b.background = shape
        b.setOnClickListener { onClick() }
        return b
    }

    private fun render() {
        root.removeAllViews()
        val list = Plan.exercises(viewDay)
        val done = progress.getDone(viewDay, dateKey)
        val total = list.sumOf { it.sets }

        // Days row
        val days = LinearLayout(this)
        days.orientation = LinearLayout.HORIZONTAL
        for (d in Plan.weekOrder) {
            val label = Plan.shortName(d)
            val b = button(label, d == viewDay) { viewDay = d; render() }
            b.textSize = 11f
            val lp = LinearLayout.LayoutParams(0, dp(44), 1f)
            lp.setMargins(dp(2), 0, dp(2), 0)
            b.layoutParams = lp
            b.setPadding(0, 0, 0, 0)
            days.addView(b)
        }
        root.addView(days)

        if (viewDay != today) {
            val back = button("Back to today", false) { viewDay = today; render() }
            root.addView(back)
        }

        root.addView(text(Plan.title(viewDay), 28f, Color.WHITE, true))

        if (list.isEmpty()) {
            root.addView(text("Rest day. Recover well.", 18f, grey))
            root.addView(text("Tomorrow: " + Plan.title(Plan.tomorrow(viewDay)), 18f, green))
            return
        }

        if (done >= total) {
            root.addView(text("All done!", 26f, green, true))
            root.addView(text("Sets done: $done of $total", 18f))
            root.addView(text("Tomorrow: " + Plan.title(Plan.tomorrow(viewDay)), 18f, grey))
            root.addView(button("Undo last set", false) {
                progress.setDone(viewDay, dateKey, done - 1); render()
            })
            return
        }

        // Find current exercise and set
        var remaining = done
        var index = 0
        while (remaining >= list[index].sets) {
            remaining -= list[index].sets
            index++
        }
        val ex = list[index]
        val setNo = remaining + 1

        root.addView(text("Exercise ${index + 1} of ${list.size}", 14f, grey))
        root.addView(text(ex.name, 26f, Color.WHITE, true))
        root.addView(text("Set $setNo of ${ex.sets}", 22f, green, true))
        root.addView(text(ex.target, 18f))
        root.addView(text("Total: $done of $total sets done", 14f, grey))

        val doneBtn = button("Done set", true) {
            progress.setDone(viewDay, dateKey, done + 1); render()
        }
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(64))
        lp.topMargin = dp(20)
        doneBtn.layoutParams = lp
        doneBtn.textSize = 20f
        root.addView(doneBtn)

        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER
        row.addView(button("Skip", false) {
            progress.setDone(viewDay, dateKey, done + 1); render()
        })
        row.addView(button("Undo", false) {
            if (done > 0) progress.setDone(viewDay, dateKey, done - 1); render()
        })
        row.addView(button("i", false) { showInfo(ex) })
        root.addView(row)

        root.addView(text("Exercise list", 16f, grey, true))
        for ((i, e) in list.withIndex()) {
            val mark = if (i < index) "done" else if (i == index) "now" else ""
            root.addView(text("${i + 1}. ${e.name}  ${e.sets} x ${e.target}  $mark", 15f,
                if (i == index) green else Color.WHITE))
        }
    }

    private fun showInfo(ex: Exercise) {
        val msg = "Equipment: ${ex.equipment}\n\n" +
            ex.cues.mapIndexed { i, c -> "${i + 1}. $c" }.joinToString("\n")
        AlertDialog.Builder(this)
            .setTitle(ex.name)
            .setMessage(msg)
            .setPositiveButton("OK", null)
            .show()
    }
}
