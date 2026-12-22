package com.wizlabs.billbox.reminders

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.wizlabs.billbox.MainActivity
import com.wizlabs.billbox.R
import com.wizlabs.billbox.engine.DueEngine
import com.wizlabs.billbox.engine.ExpiringList
import com.wizlabs.billbox.model.AppData
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Home-screen widget "Due soon" (2.4.0): the next 3 bills due, then the warranty that ends next. Plain RemoteViews, reads
 * only the phone's own file, no network, never an ad. Tap opens the Bills due screen.
 */
class DueWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val data = WarrantyAlarms.load(context)
        ids.forEach { manager.updateAppWidget(it, views(context, data)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) refresh(context)
    }

    companion object {
        private val NAMES = intArrayOf(R.id.row1_name, R.id.row2_name, R.id.row3_name, R.id.row4_name)
        private val WHENS = intArrayOf(R.id.row1_when, R.id.row2_when, R.id.row3_when, R.id.row4_when)
        private val ROWS = intArrayOf(R.id.row1, R.id.row2, R.id.row3, R.id.row4)

        /** "Today", "Tomorrow", "In 5 d" style text without plurals: short day count + the shared "days" word. */
        fun whenText(context: Context, days: Int): String = when {
            days < 0 -> context.getString(R.string.due_overdue)
            days == 0 -> context.getString(R.string.due_today_short)
            days == 1 -> context.getString(R.string.due_tomorrow_short)
            else -> "$days ${context.getString(R.string.days_short)}"
        }

        fun views(context: Context, data: AppData, today: LocalDate = LocalDate.now()): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_due_soon)
            val rows = mutableListOf<Pair<String, String>>()
            DueEngine.open(data.dueBills).take(3).forEach { b ->
                rows += b.name to whenText(context, ChronoUnit.DAYS.between(today, b.dueDate).toInt())
            }
            ExpiringList.next(data.bills, today)?.let { w ->
                rows += (w.product.ifBlank { w.store }) to whenText(context, ChronoUnit.DAYS.between(today, w.warrantyUntil).toInt())
            }
            ROWS.forEachIndexed { i, id ->
                val r = rows.getOrNull(i)
                v.setViewVisibility(id, if (r == null) android.view.View.GONE else android.view.View.VISIBLE)
                if (r != null) { v.setTextViewText(NAMES[i], r.first); v.setTextViewText(WHENS[i], r.second) }
            }
            v.setViewVisibility(R.id.widget_empty, if (rows.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE)
            if (rows.isEmpty()) v.setTextViewText(R.id.widget_empty, context.getString(R.string.widget_due_none) + "\n" + context.getString(R.string.widget_due_none_hint))
            val open = Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra("route", "due").putExtra("from_widget", true)
            v.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, 8, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            return v
        }

        fun refresh(context: Context, data: AppData? = null) {
            val app = context.applicationContext
            val mgr = AppWidgetManager.getInstance(app)
            val ids = mgr.getAppWidgetIds(ComponentName(app, DueWidget::class.java))
            if (ids.isEmpty()) return
            val d = data ?: WarrantyAlarms.load(app)
            ids.forEach { mgr.updateAppWidget(it, views(app, d)) }
        }
    }
}
