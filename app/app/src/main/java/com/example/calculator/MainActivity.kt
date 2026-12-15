package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var lastNumeric: Boolean = false
    private var stateError: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        val numericButtons = listOf(
            R.id.btn0, R.id.btn00, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in numericButtons) {
            findViewById<Button>(id).setOnClickListener { view ->
                val button = view as Button
                if (stateError) {
                    tvDisplay.text = button.text
                    stateError = false
                } else {
                    if (tvDisplay.text.toString() == "0") {
                        tvDisplay.text = button.text
                    } else {
                        tvDisplay.append(button.text)
                    }
                }
                lastNumeric = true
            }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (lastNumeric && !stateError && !lastDot) {
                tvDisplay.append(".")
                lastNumeric = false
                lastDot = true
            }
        }

        val operatorButtons = listOf(
            R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide, R.id.btnPercent
        )
        for (id in operatorButtons) {
            findViewById<Button>(id).setOnClickListener { view ->
                if (lastNumeric && !stateError) {
                    val button = view as Button
                    tvDisplay.append(button.text)
                    lastNumeric = false
                    lastDot = false
                }
            }
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            tvDisplay.text = "0"
            lastNumeric = false
            stateError = false
            lastDot = false
        }

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            val currentText = tvDisplay.text.toString()
            if (currentText.isNotEmpty() && currentText != "0") {
                val newText = currentText.dropLast(1)
                tvDisplay.text = if (newText.isEmpty()) "0" else newText
            }
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener {
            onEqual()
        }
    }

    private fun onEqual() {
        if (lastNumeric && !stateError) {
            val txt = tvDisplay.text.toString()
            try {
                val expressionStr = txt.replace("%", "/100.0")
                val expression = ExpressionBuilder(expressionStr).build()
                val result = expression.evaluate()

                if (result == result.toLong().toDouble()) {
                    tvDisplay.text = result.toLong().toString()
                } else {
                    tvDisplay.text = result.toString()
                }
                lastDot = tvDisplay.text.contains(".")
            } catch (ex: Exception) {
                tvDisplay.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }
}
