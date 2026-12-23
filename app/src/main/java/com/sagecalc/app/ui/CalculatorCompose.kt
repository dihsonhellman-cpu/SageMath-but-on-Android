package com.sagecalc.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.engine.CasEngine
import com.sagecalc.app.engine.OfflineSympyEngine
import java.math.RoundingMode

@Composable
fun CalculatorCompose(engine: CasEngine = remember { OfflineSympyEngine() }) {
    // Calculator state
    var displayString by remember { mutableStateOf("0") }
    var history by remember { mutableStateOf<List<String>>(emptyList()) }
    var precision by remember { mutableStateOf(50) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        // Toolbar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SageCalc",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Display area
        Text(
            text = if (displayString.length > 50) {
                "${displayString.substring(0, 47)}..."
            } else {
                displayString
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            fontSize = 32.sp,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )

        // History preview
        if (history.isNotEmpty()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(8.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Start,
                    horizontalAlignment = Alignment.Start
                ) {
                    history.takeLast(3).reversed().forEach { entry ->
                        Text(
                            text = entry,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7)
                        )
                    }
                }
            }
        }

        // Number buttons
        val numButtonLabels = listOf("7", "8", "9", "4", "5", "6", "1", "2", "3", "0", ".", "Del")
        val numRows = listOf(
            listOf("7", "8", "9"),
            listOf("4", "5", "6"),
            listOf("1", "2", "3"),
            listOf("0", ".", "Del")
        )

        numRows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { label ->
                    Button(
                        onClick = { onKeyPress(label) },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Operator buttons
        val opRow = listOf("+", "-", "×", "÷", "^", "√", "sin", "cos", "tan", "log", "ln", "π", "e", "(", ")", "Ans")
        // First row of operators (row separator)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            opRow.take(4).forEach { label ->
                Button(
                    onClick = { onOpPress(label) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
        // Second row of operators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            opRow.drop(4).take(4).forEach { label ->
                Button(
                    onClick = { onOpPress(label) },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Evaluate / clear buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { onEvaluate() },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Evaluate", style = MaterialTheme.typography.bodyLarge)
            }
            Button(
                onClick = { displayString = "0" },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Clear", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }

    fun onKeyPress(label: String) {
        if (label == "Del") {
            displayString = if (displayString.length > 1) displayString.dropLast() else "0"
        } else {
            if (displayString == "0" || displayString == "Error") {
                displayString = label
            } else {
                displayString += label
            }
        }
    }

    fun onOpPress(label: String) {
        // Insert operator for SymPy parsing
        if (displayString == "0") {
            displayString = label
        } else {
            displayString += " " + label
        }
    }

    fun onEvaluate() {
        val input = displayString.trim()
        if (input.isEmpty()) {
            displayString = "Error"
            return
        }
        try {
            val result = engine.evaluate(input)
            displayString = when {
                result.fraction.isDefined -> result.fraction.get.toString()
                result.bigInt.isDefined -> result.bigInt.get.toString()
                result.decimal.isDefined -> result.decimal.get.setScale(precision, RoundingMode.HALF_UP).toPlainString()
                else -> result.symbolic.get
            }
            history = history + listOf(input + " = " + displayString)
        } catch (e: Exception) {
            displayString = "Error"
        }
    }
}