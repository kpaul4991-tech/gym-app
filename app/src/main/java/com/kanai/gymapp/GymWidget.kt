package com.kanai.gymapp

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GymWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        for (id in ids) manager.updateAppWidget(id, build(context))
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_DONE) {
            val day = Plan.today()
            val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val progress = Progress(context)
            val total = Plan.exercises(day).sumOf { it.sets }
            val done = progress.getDone(day, date)
            if (done < total) progress.setDone(day, date, done + 1)
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GymWidget::class.java))
            for (id in ids) manager.updateAppWidget(id, build(context))
        }
    }

    private fun build(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_medium)
        val day = Plan.today()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val list = Plan.exercises(day)
        val done = Progress(context).getDone(day, date)
        val total = list.sumOf { it.sets }

        views.setTextViewText(R.id.w_title, Plan.title(day))
        if (list.isEmpty()) {
            views.setTextViewText(R.id.w_exercise, "Rest day")
            views.setTextViewText(R.id.w_set, "Tomorrow: " + Plan.title(Plan.tomorrow(day)))
        } else if (done >= total) {
            views.setTextViewText(R.id.w_exercise, "All done!")
            views.setTextViewText(R.id.w_set, "Sets: $done of $total")
        } else {
            var remaining = done
            var index = 0
            while (remaining >= list[index].sets) {
                remaining -= list[index].sets
                index++
            }
            val ex = list[index]
            views.setTextViewText(R.id.w_exercise, ex.name)
            views.setTextViewText(R.id.w_set, "Set ${remaining + 1} of ${ex.sets}  -  ${ex.target}")
        }

        val intent = Intent(context, GymWidget::class.java).setAction(ACTION_DONE)
        val pending = PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.w_done, pending)
        return views
    }

    companion object {
        const val ACTION_DONE = "com.kanai.gymapp.ACTION_DONE"
    }
}
