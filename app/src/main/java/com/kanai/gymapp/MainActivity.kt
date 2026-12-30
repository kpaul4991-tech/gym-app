package com.kanai.gymapp

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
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

    private val green = Color.parseColor("#9BD39B")
    private val glass = Color.parseColor("#1FFFFFFF")
    private val glassBorder = Color.parseColor("#33FFFFFF")
    private val grey = Color.parseColor("#B8C9B8")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        val scroll = ScrollView(this)
        scroll.setBackgroundResource(R.drawable.bg_screen)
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

    private fun glassBox(): LinearLayout {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(dp(16), dp(14), dp(16), dp(14))
        val shape = GradientDrawable()
        shape.cornerRadius = dp(22).toFloat()
        shape.setColor(glass)
        shape.setStroke(dp(1), glassBorder)
        box.background = shape
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        lp.topMargin = dp(12)
        box.layoutParams = lp
        return box
    }

    private fun button(label: String, filled: Boolean, onClick: () -> Unit): Button {
        val b = Button(this)
        b.text = label
        b.isAllCaps = false
        b.setTextColor(if (filled) Color.parseColor("#0B1A10") else Color.WHITE)
        val shape = GradientDrawable()
        shape.cornerRadius = dp(18).toFloat()
        shape.setColor(if (filled) green else glass)
        if (!filled) shape.setStroke(dp(1), glassBorder)
        b.background = shape
        b.setOnClickListener { onClick() }
        return b
    }

    private fun watch(name: String) {
        val q = Uri.encode("$name form short")
        val url = "https://www.youtube.com/results?search_query=$q"
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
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
            val b = button(Plan.shortName(d), d == viewDay) { viewDay = d; render() }
            b.textSize = 11f
            val lp = LinearLayout.LayoutParams(0, dp(44), 1f)
            lp.setMargins(dp(2), 0, dp(2), 0)
            b.layoutParams = lp
            b.setPadding(0, 0, 0, 0)
            days.addView(b)
        }
        root.addView(days)

        if (viewDay != today) {
            root.addView(button("Back to today", false) { viewDay = today; render() })
        }

        root.addView(text(Plan.title(viewDay), 28f, Color.WHITE, true))

        if (list.isEmpty()) {
            val box = glassBox()
            box.addView(text("Rest day", 22f, green, true))
            box.addView(text("Recover well.", 16f, grey))
            box.addView(text("Tomorrow: " + Plan.title(Plan.tomorrow(viewDay)), 16f, Color.WHITE))
            root.addView(box)
            return
        }

        // Ring card
        val ringBox = glassBox()
        ringBox.gravity = Gravity.CENTER_HORIZONTAL
        val ring = RingView(this)
        val percent = if (total == 0) 0 else (done * 100 / total)
        ring.fraction = done.toFloat() / total
        ring.centerText = "$percent%"
        ring.subText = "$done of $total sets"
        ring.layoutParams = LinearLayout.LayoutParams(dp(190), dp(190))
        ringBox.addView(ring)
        root.addView(ringBox)

        if (done >= total) {
            val box = glassBox()
            box.addView(text("All done!", 24f, green, true))
            box.addView(text("Sets done: $done of $total", 16f))
            box.addView(text("Tomorrow: " + Plan.title(Plan.tomorrow(viewDay)), 16f, grey))
            box.addView(button("Undo last set", false) {
                progress.setDone(viewDay, dateKey, done - 1); render()
            })
            root.addView(box)
            return
        }

        var remaining = done
        var index = 0
        while (remaining >= list[index].sets) {
            remaining -= list[index].sets
            index++
        }
        val ex = list[index]
        val setNo = remaining + 1

        // Current exercise card
        val cur = glassBox()
        cur.addView(text("Exercise ${index + 1} of ${list.size}", 13f, grey))
        cur.addView(text(ex.name, 24f, Color.WHITE, true))
        cur.addView(text("Set $setNo of ${ex.sets}  -  ${ex.target}", 18f, green, true))

        val doneBtn = button("Done set", true) {
            progress.setDone(viewDay, dateKey, done + 1); render()
        }
        val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(60))
        lp.topMargin = dp(14)
        doneBtn.layoutParams = lp
        doneBtn.textSize = 19f
        cur.addView(doneBtn)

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
        row.addView(button("Watch", false) { watch(ex.name) })
        cur.addView(row)
        root.addView(cur)

        // Exercise list card
        val listBox = glassBox()
        listBox.addView(text("Exercise list", 15f, grey, true))
        for ((i, e) in list.withIndex()) {
            val color = if (i == index) green else Color.WHITE
            val line = LinearLayout(this)
            line.orientation = LinearLayout.HORIZONTAL
            line.gravity = Gravity.CENTER_VERTICAL
            val t = text("${i + 1}. ${e.name}  ${e.sets} x ${e.target}", 14f, color)
            t.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            line.addView(t)
            val w = button("Watch", false) { watch(e.name) }
            w.textSize = 11f
            w.layoutParams = LinearLayout.LayoutParams(dp(78), dp(38))
            w.setPadding(0, 0, 0, 0)
            line.addView(w)
            listBox.addView(line)
        }
        root.addView(listBox)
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
