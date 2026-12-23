package com.sagecalc.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    // Calculator state
    var displayString by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var precision by remember { mutableStateOf(50) }

    // Chaquopy Python bridge
    val py by remember { Python.getInstance() }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        // Header
        Text(
            text = "SageCalc",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Display
        OutlinedTextField(
            value = displayString,
            onValueChange = { displayString = it },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            placeholder = { Text("Enter expression", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5)) },
            readOnly = false,
            keyboardOptions = android.view.KeyboardOptions(
                keyboardType = android.view.KeyboardType.TYPE_CLASS_NUMBER,
                softInputMode = android.view.KeyboardOptions.IME_FLAG_NO_EXTENSIONS
            )
        )

        // Keypad
        val numRows = listOf(
            listOf("7", "8", "9", "+"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "×"),
            listOf("0", ".", "=", "÷")
        )

        numRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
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

        // Scientific functions row
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            buttons("sin", "cos", "tan", "^")
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            buttons("√", "log", "ln", "π")
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            buttons("e", "(", ")", "Ans")
        }

        // History and result
        Spacer(modifier = Modifier.height(16.dp))

        // History preview
        if (history.isNotEmpty()) {
            Text(
                text = "History (last 3):",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7)
            )
            // Show last 3 entries
            history.takeLast(3).reversed().forEach { entry ->
                Text(
                    text = entry,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }

        // Evaluate result area
        var result by remember { mutableStateOf<String?>(null) }
        result?.takeIf { it != "0" && it != "Error" }?.let { r ->
            Text(
                text = "= $r",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }

    fun buttons(labels: String*, onPress: (String) -> Unit = { onKeyPress(it) }) {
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
                    // Empty input shows a message, never silently swallowed
                    displayString = "Enter an expression"
                    return@onKeyPress
                }
                try {
                    val py = Python.getInstance()
                    val m = py.getModule("sympy")
                    val x = m.callAttr("symbols", "x")
                    val d = py.getBuiltins().callAttr("dict")
                    d.callAttr("__setitem__", "x", x)
                    val expr = py.getModule("sympy.parsing.sympy_parser").callAttr("parse_expr", input, d)
                    val result = expr.callAttr("doit")
                    displayString = result.toString()
                    history = history + listOf(input + " = " + displayString)
                } catch (ex: Exception) {
                    displayString = "Error: ${ex.message}"
                    history = history + listOf(input + " = Error")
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