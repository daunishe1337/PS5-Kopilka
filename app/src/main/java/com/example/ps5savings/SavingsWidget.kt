package com.example.ps5savings

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.text.NumberFormat
import java.util.Locale

class SavingsWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) { updateAll(context, manager, ids) }
    companion object {
        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val prefs = context.getSharedPreferences("savings", Context.MODE_PRIVATE)
            val balance = prefs.getLong("balance", 8500L)
            val goal = 93299L
            val percent = ((balance * 100) / goal).coerceIn(0, 100).toInt()
            val fmt = NumberFormat.getIntegerInstance(Locale("ru", "RU"))
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.savings_widget)
                views.setTextViewText(R.id.widgetBalance, "${fmt.format(balance)} ₽")
                views.setTextViewText(R.id.widgetProgress, "$percent% накоплено")
                views.setTextViewText(R.id.widgetRemaining, "Осталось ${fmt.format((goal - balance).coerceAtLeast(0))} ₽")
                views.setProgressBar(R.id.widgetBar, 100, percent, false)
                val intent = Intent(context, MainActivity::class.java)
                val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                views.setOnClickPendingIntent(R.id.widgetRoot, pending)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
