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
import com.wizlabs.billbox.data.Fmt
import com.wizlabs.billbox.engine.ExpiringList
import com.wizlabs.billbox.model.AppData
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Home-screen widget "Next warranty": the item whose warranty ends next and the days left; tap opens that bill.
 * Plain RemoteViews (Glance is not in the offline cache). Reads only the phone's own file; no network. Refreshes when the
 * app changes data, at the daily date change and when the system asks. Never shows an ad.
 */
class WarrantyWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val data = WarrantyAlarms.load(context)
        ids.forEach { manager.updateAppWidget(it, views(context, data)) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIME_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) refresh(context)
    }

    companion object {
        fun views(context: Context, data: AppData, today: LocalDate = LocalDate.now()): RemoteViews {
            val v = RemoteViews(context.packageName, R.layout.widget_next_warranty)
            val next = ExpiringList.next(data.bills, today)
            val open = Intent(context, MainActivity::class.java).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (next == null) {
                v.setTextViewText(R.id.widget_item, context.getString(R.string.widget_none))
                v.setTextViewText(R.id.widget_days, "")
                v.setTextViewText(R.id.widget_date, context.getString(R.string.widget_none_hint))
            } else {
                val days = ChronoUnit.DAYS.between(today, next.warrantyUntil).toInt()
                v.setTextViewText(R.id.widget_item, next.product.ifBlank { next.store })
                v.setTextViewText(R.id.widget_days, if (days == 0) context.getString(R.string.widget_today) else context.resources.getQuantityString(R.plurals.widget_days_left, days, days))
                v.setTextViewText(R.id.widget_date, Fmt.date(next.warrantyUntil!!))
                open.putExtra(WarrantyAlarms.EXTRA_BILL, next.id).putExtra("from_widget", true)
            }
            v.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, 7, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            return v
        }

        /** Re-draws every placed widget from the given data (or the phone's file). Cheap; safe from any thread. */
        fun refresh(context: Context, data: AppData? = null) {
            val app = context.applicationContext
            val mgr = AppWidgetManager.getInstance(app)
            val ids = mgr.getAppWidgetIds(ComponentName(app, WarrantyWidget::class.java))
            if (ids.isEmpty()) return
            val d = data ?: WarrantyAlarms.load(app)
            ids.forEach { mgr.updateAppWidget(it, views(app, d)) }
        }
    }
}
