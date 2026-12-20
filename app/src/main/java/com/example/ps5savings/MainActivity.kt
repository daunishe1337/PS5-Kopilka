package com.example.ps5savings

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {
    private val goal = 93299L
    private val prefs by lazy { getSharedPreferences("savings", Context.MODE_PRIVATE) }
    private val money = NumberFormat.getIntegerInstance(Locale("ru", "RU"))
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val balanceView = findViewById<TextView>(R.id.balance)
        val remainingView = findViewById<TextView>(R.id.remaining)
        val percentView = findViewById<TextView>(R.id.percent)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val amountInput = findViewById<EditText>(R.id.amountInput)
        fun refresh() {
            val balance = prefs.getLong("balance", 8500L)
            val percent = ((balance * 100) / goal).coerceIn(0, 100).toInt()
            balanceView.text = "${money.format(balance)} ₽"
            remainingView.text = "Осталось: ${money.format((goal - balance).coerceAtLeast(0))} ₽"
            percentView.text = "$percent% накоплено"
            progress.progress = percent
            updateWidget()
        }
        findViewById<Button>(R.id.addButton).setOnClickListener {
            val amount = amountInput.text.toString().toLongOrNull()
            if (amount == null || amount <= 0) Toast.makeText(this, "Введи сумму больше нуля", Toast.LENGTH_SHORT).show() else {
                prefs.edit().putLong("balance", prefs.getLong("balance", 8500L) + amount).apply()
                amountInput.text.clear(); refresh()
            }
        }
        findViewById<Button>(R.id.subtractButton).setOnClickListener {
            val amount = amountInput.text.toString().toLongOrNull()
            if (amount == null || amount <= 0) Toast.makeText(this, "Введи сумму больше нуля", Toast.LENGTH_SHORT).show() else {
                val current = prefs.getLong("balance", 8500L)
                if (amount > current) Toast.makeText(this, "На копилке недостаточно денег", Toast.LENGTH_SHORT).show() else {
                    prefs.edit().putLong("balance", current - amount).apply()
                    amountInput.text.clear(); refresh()
                }
            }
        }
        refresh()
    }
    private fun updateWidget() {
        val manager = AppWidgetManager.getInstance(this)
        val ids = manager.getAppWidgetIds(ComponentName(this, SavingsWidget::class.java))
        if (ids.isNotEmpty()) SavingsWidget.updateAll(this, manager, ids)
    }
}
