package com.example.pr_24103_medvedev_pr9  // ТВОЙ ПАКЕТ!

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pr_24103_medvedev_pr9.ui.theme.Pz9Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Pz9Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf(0.0) }
    var operation by remember { mutableStateOf("") }
    var isNewNumber by remember { mutableStateOf(true) }

    fun clear() {
        display = "0"
        firstNumber = 0.0
        operation = ""
        isNewNumber = true
    }

    fun inputNumber(number: String) {
        if (display == "Ошибка") {
            clear()
            return
        }
        if (isNewNumber) {
            display = if (number == ".") "0." else number
            isNewNumber = false
        } else {
            if (number == "." && display.contains(".")) return
            if (display.length >= 12) return
            display += number
        }
    }

    fun selectOperation(op: String) {
        if (display == "Ошибка") return
        firstNumber = display.toDoubleOrNull() ?: 0.0
        operation = op
        isNewNumber = true
    }

    fun percent() {
        val current = display.toDoubleOrNull() ?: 0.0
        display = (current / 100).toString()
        isNewNumber = true
    }

    fun calculate() {
        val secondNumber = display.toDoubleOrNull() ?: 0.0
        val result = when (operation) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> {
                if (secondNumber == 0.0) {
                    display = "Ошибка"
                    operation = ""
                    isNewNumber = true
                    return
                }
                firstNumber / secondNumber
            }
            else -> secondNumber
        }
        display = if (result % 1.0 == 0.0) {
            result.toLong().toString()
        } else {
            String.format("%.6f", result).trimEnd('0').trimEnd('.')
        }
        operation = ""
        isNewNumber = true
    }

    val rows = listOf(
        listOf("C", "±", "%", "/"),
        listOf("7", "8", "9", "*"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            fontSize = 64.sp,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1
        )

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { symbol ->
                    if (symbol == "0") {
                        Button(
                            onClick = { inputNumber(symbol) },
                            modifier = Modifier
                                .weight(2f)
                                .height(75.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )
                        ) {
                            Text(
                                text = symbol,
                                fontSize = 28.sp,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    } else {
                        val bgColor = when {
                            symbol in "+-*/=" -> MaterialTheme.colorScheme.primary
                            symbol in "C±%" -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.tertiary
                        }
                        val textColor = when {
                            symbol in "+-*/=" -> MaterialTheme.colorScheme.onPrimary
                            symbol in "C±%" -> Color.Black
                            else -> MaterialTheme.colorScheme.onTertiary
                        }

                        Button(
                            onClick = {
                                when (symbol) {
                                    "+", "-", "*", "/" -> selectOperation(symbol)
                                    "=" -> calculate()
                                    "." -> inputNumber(".")
                                    "C" -> clear()
                                    "%" -> percent()
                                    "±" -> {
                                        val current = display.toDoubleOrNull() ?: 0.0
                                        display = (-current).toString()
                                    }
                                    else -> inputNumber(symbol)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(75.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = bgColor)
                        ) {
                            Text(
                                text = symbol,
                                fontSize = 28.sp,
                                color = textColor,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}