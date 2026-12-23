package com.sagecalc.app.ui.cells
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

import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.unit.dp
import com.sagecalc.app.domain.ExactValue
import com.sagecalc.app.domain.variables.VariableRepository
import com.sagecalc.app.engine.CasEngine

/**
 * Notebook cell composable representing a single CAS cell.
 * Features:
 * - Input field with syntax highlighting hints
 * - Run button
 * - Output area with LaTeX/pretty-math rendering
 * - Variable references from previous cells
 * - Persistent variable repository
 */
@Composable
fun NotebookCell(
    cellIndex: Int,
    initialContent: String = "",
    onRun: (String) -> Unit,
    onOutput: (String) -> Unit,
    engine: CasEngine,
    varRepository: VariableRepository,
    readOnly: Boolean = false,
) {
    var input by remember { mutableStateOf(initialContent) }
    var output by remember { mutableStateOf<String?>(null) }
    var isRunning by remember { mutableStateOf(false) }

    // Extract variable references from input (e.g., "x", "y", "z" used in previous cells)
    val referencedVariables: List<String> {
        val refs = input.split(" ")
            .filter { it.length == 1 && it.toLowerCase() in 'a'..'z' }
            .distinct()
        return refs.filter { varRepository.exists(it) }
    }

    // Get variable values for display in hints
    val variableHints: String {
        varRepository.getAllNames().take(5).map { name ->
            "${name}=${varRepository.get(name)}"
        }.joinToString(", ")
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        verticalArrangement = Arrangement.Start,
        horizontalAlignment = Alignment.Start
    ) {
        // Header row with cell index and run button
        Surface(
            modifier = Modifier.fillMaxWidth().height(44.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "C$cellIndex",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6),
                )

                if (!readOnly) {
                    Button(
                        onClick = {
                            isRunning = true
                            try {
                                // Execute the cell
                                onRun(input)
                                // Get output (would be set asynchronously in real implementation)
                                output = " execution completed "
                            } catch (e: Exception) {
                                output = "Error: ${e.message}"
                            } finally {
                                isRunning = false
                            }
                        },
                        modifier = Modifier.size(36.dp),
                        enabled = !isRunning
                    ) {
                        if (isRunning) {
                            Text(text = "⏳", color = MaterialTheme.colorScheme.primary)
                        } else {
                            Icon(
                                imageVector = androidx.compose.material.icons.filled.PlayArrow,
                                contentDescription = "Run cell"
                            )
                        }
                    }
                } else {
                    Text(
                        text = "⏹",
                        contentDescription = "Cell locked"
                    )
                }
            }
        }

        // Input area with syntax highlighting hints
        if (readOnly) {
            // Read-only display of output
            Text(
                text = output ?: "No output",
                modifier = Modifier.fillMaxWidth().padding(4.dp, 8.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            TextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.fillMaxWidth().padding(4.dp, 4.dp, 4.dp, 8.dp),
                singleLine = false,
                softKeyboardMode = TextFieldDefaults.SoftKeyboardMode.Unspecified,
                placeholder = {
                    if (cellIndex == 0) {
                        Text(
                            text = "Enter Sage/SymPy expression\ne.g., integrate(sin(x), x), factor(x^2-1)",
                            style = MaterialTheme.typography.bodyLarge,
                           color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4)
                        )
                    } else {
                        Text(
                            text = "Cell $cellIndex • Variables available: $variableHints",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha: 0.5)
                        )
                    }
                },
                maxLines = 3,
                    // Run on Ctrl+Enter or just Enter
                    onRun(input)
                })
            )
        }

        // Output area
        if (output != null && output.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(4.dp, 4.dp).height(80.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Start,
                    horizontalAlignment = Alignment.Start
                ) {
                    // LaTeX-rendered output if possible, plain text fallback
                    var outputDisplay = output
                    // Try to detect LaTeX and render it
                    if (output.contains("\\(") || output.contains("$$")) {
                        // LaTeX mode - in real app would use WebView with MathJax
                        Text(
                            text = output,
                            modifier = Modifier.padding(4.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        // Plain text or exact value
                        Text(
                            text = formatOutput(output),
                            modifier = Modifier.padding(4.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    // Button to copy result
                    if (!readOnly) {
                        Button(
                            onClick = { /* copy to clipboard */ },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = "Copy",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5),
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Format output for display - convert exact values to readable strings */
    private fun formatOutput(output: String): String {
        // If it looks like a fraction, keep it exact
        if (output.contains("/") && !output.contains("*")) {
            return output
        }
        // If it's a decimal with many digits, truncate
        if (output.contains(".") && output.split(".").last.length > 10) {
            return output.substring(0, 10) + "..."
        }
        return output
    }

    /**
     * Determine keyboard type based on input mode
     */
        // For CAS mode, return text; for numeric, return number
    }
}