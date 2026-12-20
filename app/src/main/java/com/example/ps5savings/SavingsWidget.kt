package com.example.ps5savings

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.widget.RemoteViews
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class SavingsWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) { updateAll(context, manager, ids) }
    companion object {
        // Wikimedia Commons thumbnail of the real PS5 photo; small enough for RemoteViews.
        private const val PHOTO_URL = "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1b/PlayStation_5_and_DualSense_with_transparent_background.png/500px-PlayStation_5_and_DualSense_with_transparent_background.png"

        fun updateAll(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val prefs = context.getSharedPreferences("savings", Context.MODE_PRIVATE)
            val balance = prefs.getLong("balance", 8545L)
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
            Thread {
                try {
                    val connection = URL(PHOTO_URL).openConnection()
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    connection.setRequestProperty("User-Agent", "PS5-Kopilka/1.0 (Android widget)")
                    connection.getInputStream().use { stream ->
                        val bitmap = BitmapFactory.decodeStream(stream) ?: return@Thread
                        ids.forEach { id ->
                            val photoViews = RemoteViews(context.packageName, R.layout.savings_widget)
                            photoViews.setTextViewText(R.id.widgetBalance, "${fmt.format(balance)} ₽")
                            photoViews.setTextViewText(R.id.widgetProgress, "$percent% накоплено")
                            photoViews.setTextViewText(R.id.widgetRemaining, "Осталось ${fmt.format((goal - balance).coerceAtLeast(0))} ₽")
                            photoViews.setProgressBar(R.id.widgetBar, 100, percent, false)
                            photoViews.setImageViewBitmap(R.id.widgetPs5Image, bitmap)
                            val openIntent = Intent(context, MainActivity::class.java)
                            val openPending = PendingIntent.getActivity(context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                            photoViews.setOnClickPendingIntent(R.id.widgetRoot, openPending)
                            manager.updateAppWidget(id, photoViews)
                        }
                        bitmap.recycle()
                    }
                } catch (_: Exception) {
                    // Keep the vector fallback only if Wikimedia is genuinely unreachable.
                }
            }.start()
        }
    }
}
