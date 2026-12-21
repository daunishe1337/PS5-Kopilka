package com.example.ps5savings

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private val goal = 95399L
    private val prefs by lazy { getSharedPreferences("savings", Context.MODE_PRIVATE) }
    private val money = NumberFormat.getIntegerInstance(Locale("ru", "RU"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        loadConsolePhoto()

        val balanceView = findViewById<TextView>(R.id.balance)
        val remainingView = findViewById<TextView>(R.id.remaining)
        val percentView = findViewById<TextView>(R.id.percent)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val amountInput = findViewById<EditText>(R.id.amountInput)

        fun refresh() {
            val balance = prefs.getLong("balance", 8545L)
            val percent = ((balance * 100) / goal).coerceIn(0, 100).toInt()
            balanceView.text = "${money.format(balance)} ₽"
            remainingView.text = "Осталось: ${money.format((goal - balance).coerceAtLeast(0))} ₽"
            percentView.text = "$percent% накоплено"
            progress.progress = percent
            updateWidget()
        }

        findViewById<Button>(R.id.addButton).setOnClickListener {
            val amount = amountInput.text.toString().toLongOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Введи сумму больше нуля", Toast.LENGTH_SHORT).show()
            } else {
                prefs.edit().putLong("balance", prefs.getLong("balance", 8545L) + amount).apply()
                amountInput.text.clear()
                refresh()
            }
        }

        findViewById<Button>(R.id.subtractButton).setOnClickListener {
            val amount = amountInput.text.toString().toLongOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Введи сумму больше нуля", Toast.LENGTH_SHORT).show()
            } else {
                val current = prefs.getLong("balance", 8500L)
                if (amount > current) {
                    Toast.makeText(this, "На копилке недостаточно денег", Toast.LENGTH_SHORT).show()
                } else {
                    prefs.edit().putLong("balance", current - amount).apply()
                    amountInput.text.clear()
                    refresh()
                }
            }
        }
        refresh()
    }

    private fun loadConsolePhoto() {
        val image = findViewById<ImageView>(R.id.ps5Image)
        Thread {
            try {
                val connection = URL("https://upload.wikimedia.org/wikipedia/commons/1/1b/PlayStation_5_and_DualSense_with_transparent_background.png").openConnection()
                connection.connectTimeout = 12000
                connection.readTimeout = 12000
                connection.setRequestProperty("User-Agent", "PS5-Kopilka/1.0")
                connection.getInputStream().use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) runOnUiThread { image.setImageBitmap(bitmap) }
                }
            } catch (_: Exception) {
                // Keep the built-in PlayStation-style placeholder if the image is unavailable.
            }
        }.start()
    }

    private fun updateWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, SavingsWidget::class.java))
        if (ids.isNotEmpty()) SavingsWidget.updateAll(this, manager, ids)
    }
}