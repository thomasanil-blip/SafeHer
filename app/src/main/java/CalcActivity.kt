package com.example.safeher

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class CalcActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private var entry = ""
    private var total: Double? = null
    private var op: String? = null
    private var showingResult = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            fitsSystemWindows = true
            setPadding(24, 24, 24, 24)
        }
        display = TextView(this).apply {
            text = "0"
            textSize = 48f
            gravity = Gravity.END or Gravity.BOTTOM
        }
        root.addView(display, LinearLayout.LayoutParams(-1, 0, 2f))

        listOf("7 8 9 ÷", "4 5 6 ×", "1 2 3 −", "C 0 . +", "=").forEach { line ->
            val row = LinearLayout(this)
            line.split(" ").forEach { key ->
                val button = Button(this).apply {
                    text = key
                    textSize = 24f
                    setOnClickListener { press(key) }
                }
                row.addView(button, LinearLayout.LayoutParams(0, -1, 1f))
            }
            root.addView(row, LinearLayout.LayoutParams(-1, 0, 1f))
        }
        setContentView(root)
    }

    private fun press(key: String) {
        when (key) {
            "C" -> { entry = ""; total = null; op = null; display.text = "0" }
            "+", "−", "×", "÷" -> {
                calculate()
                op = key
                entry = ""
            }
            "=" -> {
                // Secret code: 112 then = starts the demo SOS
                if (entry == "112" && op == null) setResult(RESULT_OK)
                calculate()
                op = null
                entry = total?.let { format(it) } ?: ""
                total = null
                showingResult = true
                return
            }
            else -> {
                if (showingResult) entry = ""
                if (key == "." && "." in entry) return
                entry += key
                display.text = entry
            }
        }
        showingResult = false
    }

    private fun calculate() {
        val value = entry.toDoubleOrNull() ?: return
        val current = total
        val result = if (current == null) value else when (op) {
            "+" -> current + value
            "−" -> current - value
            "×" -> current * value
            "÷" -> current / value
            else -> value
        }
        if (!result.isFinite()) {
            total = null
            display.text = "Error"
        } else {
            total = result
            display.text = format(result)
        }
    }

    private fun format(n: Double) =
        java.math.BigDecimal.valueOf(n).stripTrailingZeros().toPlainString()
}