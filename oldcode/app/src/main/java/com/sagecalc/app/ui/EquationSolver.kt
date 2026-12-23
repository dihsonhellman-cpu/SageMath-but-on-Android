package com.sagecalc.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.math.BigInteger
import java.math.BigDecimal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.engine.CasEngine

/**
 * Equation solver screen for people who don't know CAS syntax.
 * Type equation, pick variable, get exact + numeric solutions with steps.
 */
@Composable
fun EquationSolverScreen(
    engine: CasEngine = remember { OfflineSympyEngine() },
    modifier: Modifier = Modifier,
) {
    var equation by remember { mutableStateOf<String>("") }
    var variable by remember { mutableStateOf<String>("x") }
    var solutions by remember { mutableStateOf<List<ExactValue>>(emptyList()) }
    var showSteps by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Common variables
    val commonVars = listOf("x", "y", "z", "t")

    Column(
        modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // Toolbar
        Surface(
            modifier = Modifier.fillMaxWidth().height(56.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Equation Solver",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Button(onClick = {}) {
                    Text("?", style = MaterialTheme.typography.bodyLarge)
                        .contentDescription = "Help"
                }
            }
        }

        // Equation input
        Surface(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.Start
            ) {
                TextField(
                    value = equation,
                    onValueChange = { equation = it },
                    placeholder = { Text("Enter equation, e.g. x^2 - 4 = 0") },
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                )

                // Variable selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Solve for:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5))
                    Box(
                        modifier = Modifier.width(100.dp).height(40.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(variable, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Solve button
                Button(
                    onClick = {
                        try {
                            error = null
                            solutions = engine.solve(equation, variable)
                        } catch (e: Exception) {
                            error = "Failed to solve: ${e.message}"
                            solutions = emptyList()
                        }
                    }
                ) {
                    Text("Solve", style = MaterialTheme.typography.labelLarge)
                }

                // Error display
                if (error != null) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(4.dp)
                    )
                }

                // Results
                if (solutions.isNotEmpty()) {
                    Text("Solutions:", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.Start,
                        horizontalAlignment = Alignment.Start
                    ) {
                        solutions.forEachIndexed { idx, sol ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 0.dp
                            ) {
                                Text(
                                    text = "x = $sol",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }

                // Steps toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { showSteps = !showSteps },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Text(
                            text = if (showSteps) "Hide steps" else "Show steps",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}