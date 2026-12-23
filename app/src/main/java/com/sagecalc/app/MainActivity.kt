package com.sagecalc.app

import android.os.Bundle
import android.view.KeyboardOptions
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.Alignment
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        if (!Python.isStarted()) Python.start(AndroidPlatform(this))
        setContent {
            MaterialTheme {
                CalcUI()
            }
        }
    }
}

@Composable
fun CalcUI() {
    var displayString by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf(emptyList<String>()) }
    var precision: Int = 50
    val py = remember { Python.getInstance() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = androidx.compose.Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "SageCalc",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = displayString,
            onValueChange = { displayString = it },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            placeholder = { Text("Enter expression", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5)) },
            readOnly = false,
            keyboardOptions = android.view.KeyboardOptions(
                keyboardType = KeyboardOptions.TYPE_CLASS_NUMBER,
                softInputMode = KeyboardOptions.IME_FLAG_NO_EXTENSIONS
            )
        )

        val numRows = listOf(
            listOf("7", "8", "9", "+"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "×"),
            listOf("0", ".", "=", "÷")
        )

        numRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = androidx.compose.foundtion.Arrangement.SpaceEvenly
            ) {
                row.forEach { label ->
                    OutlinedButton(
                        onClick = { onKeyPress(label) },
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Text(text = label)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = androidx.compose.foundtion.Arrangement.SpaceEvenly
        ) {
            buttons(listOf("sin", "cos", "tan", "^"))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = androidx.compose.foundtion.Arrangement.SpaceEvenly
        ) {
            buttons(listOf("√", "log", "ln", "π"))
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = androidx.compose.foundtion.Arrangement.SpaceEvenly
        ) {
            buttons(listOf("e", "(", ")", "Ans"))
        }

        androidx.compose.Spacer(modifier = Modifier.height(16.dp))

        if (history.isNotEmpty()) {
            Text(
                text = "History (last 3):",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7)
            )
            history.takeLast(3).reversed().forEach { entry ->
                Text(
                    text = entry,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }

        var result by remember { mutableStateOf<String?>(null) }
        result?.takeIf { it != "0" && it != "Error" }?.let { r ->
            Text(
                text = "= $r",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    fun buttons(labels: List<String>) {
        labels.forEach { label ->
            OutlinedButton(
                onClick = { onKeyPress(label) },
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text(text = label)
            }
        }
    }

    fun onKeyPress(label: String) {
        when (label) {
            "=" -> {
                val input = displayString.trim()
                if (input.isEmpty() || input == "0") {
                    displayString = "Enter an expression"
                    return@onKeyPress
                }
                try {
                    val m = py.getModule("sympy")
                    val x = m.callAttr("symbols", "x")
                    val d = py.getBuiltins().callAttr("dict")
                    d.callAttr("__setitem__", "x", x)
                    val expr = py.getModule("sympy.parsing.sympy_parser").callAttr("parse_expr", input, d)
                    val result = expr.callAttr("doit")
                    displayString = result.toString()
                    history = listOf(input + " = " + displayString) + history
                } catch (ex: Exception) {
                    displayString = "Error: ${ex.message}"
                    history = listOf(input + " = Error") + history
                }
            }
            "Del" -> {
                displayString = if (displayString.length > 1) displayString.dropLast() else "0"
            }
            else -> {
                if (displayString == "0" || displayString == "Error") {
                    displayString = label
                } else {
                    displayString += label
                }
            }
        }
    }
}